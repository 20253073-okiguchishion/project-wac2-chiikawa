package com.swack.hcs.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.swack.hcs.bean.ChatLog;
import com.swack.hcs.bean.ChatUnReaded;
import com.swack.hcs.bean.IsStared;
import com.swack.hcs.bean.LookOrReadedButton;
import com.swack.hcs.bean.MustLook;
import com.swack.hcs.bean.MustLookCount;
import com.swack.hcs.bean.ReactionSummary;
import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.StaredChatLog;
import com.swack.hcs.repository.ChatRepository;
import com.swack.hcs.util.AppConstants;

/**
 * チャット機能を実行するサービスクラス.
 * チャットルームの取得、チャットログの保存、編集、削除の管理などを行います。
 */
@Transactional
@Service
public class ChatService {

  @Autowired
  private ChatRepository chatRepository;

  /**
   * 指定されたルームIDとユーザーIDに基づいたチャットルーム情報取得.
   *
   * @param roomId チャットルームのID
   * @param userId ユーザーのID
   * @return 取得したチャットルームの情報
   */
  public Room getRoom(String roomId, String userId) {
    Room room = chatRepository.getRoom(roomId);

    if (room.directed()) {
      // ダイレクト用の追加部屋情報を取得
      room = chatRepository.getDirect(room, userId);
    }

    return room;
  }

  /**
   * 指定されたユーザーIDに関連するすべてのチャットルームリスト取得.
   *
   * @param userId ユーザーのID
   * @return チャットルームのリスト
   */
  public ArrayList<Room> getRoomList(String userId) {
    return chatRepository.getRoomList(userId);
  }

  /**
   * 指定されたユーザーIDに関連するダイレクトチャットリスト取得.
   *
   * @param userId ユーザーのID
   * @return ダイレクトチャットのリスト
   */
  public ArrayList<Room> getDirectList(String userId) {
    return chatRepository.getDirectList(userId);
  }

  /**
   * 指定されたユーザーIDとルームIDに基づいたチャットログリスト取得.
   *
   * @param userId ユーザーのID
   * @param roomId チャットルームのID
   * @return チャットログのリスト
   */
  public List<ChatLog> getChatlogList(String userId, String roomId) {
    List<ChatLog> chatLogList = chatRepository.getChatlogList(roomId);

    return chatLogList;
  }

  /**
   * チャットログ保存.
   *
   * @param roomId  チャットルームのID
   * @param userId  ユーザーのID
   * @param message メッセージの内容
   */
  public void saveChatLog(String roomId, String userId, String message) {
    chatRepository.saveChatlog(roomId, userId, message);
  }

  /**
   * メッセージにスターを付ける
   *
   * @param chatLogId チャットログID
   *
   */
  public void star(String userId, int chatLogId) {
    chatRepository.star(userId, chatLogId);
  }

  /**
   * ユーザーごとの、スターの付いたメッセージを一覧表示
   *
   * @param userId ユーザーID
   *
   * @return チャットログリスト
   */
  public List<StaredChatLog> getStaredChatLogList(String userId) {
    List<StaredChatLog> staredChatLogList = chatRepository.getStaredMessages(userId);

    return staredChatLogList;
  }

  /**
   * メッセージに付けていたスターを削除
   *
   * @param userId    スターを付けたユーザーのID
   * @param chatLogId スターが付いていたチャットログID
   *
   */
  public void deleteStar(String userId, int chatLogId) {
    chatRepository.deleteStar(userId, chatLogId);
  }

  /**
   * 現在ログイン中のユーザーが、アクセス中のルームの各チャットに対してスターをつけているか検証
   *
   * @param roomId 部屋ID
   * @param userId ユーザーID
   *
   * @return 検証結果（ユーザーID,チャットID,検証結果のデータセット・リスト形式）
   */
  public List<IsStared> staredCheck(String roomId, String userId) {
    List<IsStared> isStaredList = chatRepository.staredCheck(roomId, userId);

    return isStaredList;
  }

  /**
   * メッセージの編集
   *
   * @param chatLogId チャットログID
   * @param userId    ユーザーID
   * @param message   新しいメッセージ内容
   * @param isAdmin   管理者かどうかのフラグ
   *
   * @return 編集が成功した場合はtrue、失敗した場合はfalse
   */
  public boolean updateMessage(Integer chatLogId, String userId, String message, boolean isAdmin) {
    int rows;
    if (isAdmin) {
      rows = chatRepository.updateMessageAsAdmin(chatLogId, message);
    } else {
      rows = chatRepository.updateMessage(chatLogId, userId, message);
    }
    if (rows == 1) {
      return true;
    }
    return false;
  }

  /**
   * メッセージの妥当性チェック
   *
   * @param message メッセージ内容
   *
   * @return 妥当なメッセージであればtrue、そうでなければfalse
   */
  public boolean isMessageValid(String message) {
    if (message == null || message.length() > AppConstants.MAX_MESSAGE_LENGTH) {
      return false;
    }

    return true;
  }

  /**
   * メッセージの削除
   *
   * @param chatLogId チャットログID
   * @param userId    ユーザーID
   * @param isAdmin   管理者かどうかのフラグ
   *
   * @return 削除が成功した場合はtrue、失敗した場合はfalse
   */
  public boolean deleteMessage(Integer chatLogId, String userId, boolean isAdmin) {
    int rows;
    if (isAdmin) {
      rows = chatRepository.deleteMessageAsAdmin(chatLogId);
    } else {
      rows = chatRepository.deleteMessage(chatLogId, userId);
    }
    if (rows == 1) {
      return true;
    }
    return false;
  }

  /**
   * ユーザーごと、ルームごとの未読のメッセージ数をカウント
   *
   * @param userId ユーザーID
   *
   * @return ユーザーごと、ルームごとの未読のメッセージ数（リスト形式）
   */
  public List<ChatUnReaded> unReadedCount(String userId) {
    List<ChatUnReaded> chatUnReadedList = chatRepository.unReadedCount(userId);

    return chatUnReadedList;
  }

  /**
   * 未読フラグを削除
   * ルームにアクセスしたとき、各チャットの未読フラグ（ユーザーＩＤ一覧）に自分が入っていた場合、削除します。
   *
   * @param roomId 部屋ID
   * @param userId ユーザーID
   *
   * @return 保存結果
   */
  public boolean deleteUnReaded(String roomId, String userId) {
    boolean result = chatRepository.deleteUnReaded(roomId, userId);

    return result;
  }

  /**
   * 現在アクセスしているルーム内の各チャットにおいて、現在ログイン中のユーザーのものであるか検証
   * そのチャットがログイン中のユーザーのものであれば、他のメンバーに絶対見てほしいと知らせる「見れよ」ボタンを自分のチャットに,
   * そうでなければ（他のメンバーのチャットなら）自分はもう確認したと示す「見たよ」ボタンを自分以外のチャットに表示します。
   *
   * @param roomId 部屋ＩＤ
   * @param userId ユーザーＩＤ
   *
   * @return チャットＩＤと検証結果のデータセット（リスト形式）
   */
  public List<LookOrReadedButton> isMyChat(String roomId, String userId) {
    List<LookOrReadedButton> lookOrReadedButtonList = chatRepository.isMyChat(roomId, userId);

    return lookOrReadedButtonList;
  }

  /**
   * メッセージの「見れよ」フラグをON
   *
   * @param chatLogId チャットログID
   *
   * @return 処理の結果
   */
  public boolean lookmeFlgOn(int chatLogId) {
    int rows = chatRepository.lookmeFlgOn(chatLogId);

    if (rows == AppConstants.EXPECTED_UPDATE_COUNT) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * メッセージを投稿したユーザーが「見れよ」をマークすると自分以外のすべてのメンバーに確認義務が発生します。
   * そのため、「見たよ」をマークしていないユーザー一覧をDBに格納します。
   *
   * @param chatLogId チャットID
   * @param roomId    部屋ID
   * @param userId    ユーザーID
   *
   * @return 処理の結果
   */
  public boolean unLookedInsert(int chatLogId, String roomId, String userId) {
    int rows = chatRepository.unLookedInsert(chatLogId, roomId, userId);

    if (rows == AppConstants.EXPECTED_UPDATE_COUNT) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * 指定のユーザーが、アクセス中のルームの各メッセージに対して確認義務があるか確認
   * 確認義務のあるメッセージには、投稿者によって「見れよ」がマークされています。
   * （「見たよ」をマークすると義務が消えます。）
   *
   * @param roomId 部屋ID
   * @param userId ユーザーID
   *
   * @return アクセス中のルームの各メッセージに対する確認義務（リスト形式）
   */
  public List<MustLook> mustLookCheck(String roomId, String userId) {
    List<MustLook> mustLookList = chatRepository.mustLookCheck(roomId, userId);

    return mustLookList;
  }

  /**
   * ユーザーごと、ルームごとに、「見れよ」がマークされたメッセージに「見たよ」をマークしていない数をカウント
   *
   * @param userId ユーザーＩＤ
   *
   * @return ユーザーごと、ルームごとに、「見れよ」がマークされたメッセージに「見たよ」をマークしていない数（リスト形式）
   */
  public List<MustLookCount> unLookedCount(String userId) {
    List<MustLookCount> mustLookCountList = chatRepository.unLookedCount(userId);

    return mustLookCountList;
  }

  /**
   * 「見たよ」をマークしていないユーザー一覧から、マークしたユーザーIDを削除
   *
   * @param chatLogId チャットID
   * @param userId    ユーザーID
   *
   * @return 処理の結果
   */
  public boolean lookedAndDelete(int chatLogId, String userId) {
    int rows = chatRepository.lookedAndDelete(chatLogId, userId);

    if (rows == AppConstants.EXPECTED_UPDATE_COUNT) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * メッセージの「見れよ」フラグをOFF
   * このとき、自動的にフラグがOFFにされたメッセージに対する、他ユーザーの確認義務もなくなります。
   *
   * @param chatLogId チャットログID
   *
   * @return 処理の結果
   */
  public boolean lookmeFlgOff(int chatLogId) {
    int rows1 = chatRepository.lookmeFlgOff(chatLogId);
    int rows2 = chatRepository.flgOffAndDelete(chatLogId);

    if (rows1 == AppConstants.EXPECTED_UPDATE_COUNT && rows2 == AppConstants.EXPECTED_UPDATE_COUNT) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * メッセージにリアクションを付ける/外す
   *
   * @param chatLogId    チャットログID
   * @param userId       ユーザーID
   * @param reactiontype リアクションの種類
   *
   * @return リアクションの付け外しが成功した場合はtrue、失敗した場合はfalse
   */
  public boolean toggleReaction(Integer chatLogId, String userId, String reactiontype) {
    int result = chatRepository.deleteReaction(chatLogId, userId, reactiontype);
    if (result == 0) {
      int res = chatRepository.insertReaction(chatLogId, userId, reactiontype);
      if (res == 0) {
        return false;
      }
    }
    return true;
  }

  /**
   * ルーム内の各チャットに対して、リアクションの集計情報を取得する
   *
   * @param roomId ルームID
   * @param userId ユーザーID
   *
   * @return チャットIDとリアクションの集計情報のデータセット（マップ形式）
   */
  public Map<Integer, List<ReactionSummary>> getReactionMap(String roomId, String userId) {
    return chatRepository.getReactionMap(roomId, userId);
  }

  /**
   * ユーザーごと、ルームごとの未読のメッセージ数をカウントし、マップ形式で返す
   *
   * @param userId ユーザーID
   *
   * @return ルームIDをキー、未読メッセージ数を値とするマップ
   */
  public Map<String, Integer> getUnReadedMap(String userId) {
    List<ChatUnReaded> chatUnReadedList = chatRepository.unReadedCount(userId);
    Map<String, Integer> unReadedMap = new java.util.HashMap<>();
    for (ChatUnReaded chatUnReaded : chatUnReadedList) {
      unReadedMap.put(chatUnReaded.roomId(), chatUnReaded.unReadCount());
    }
    return unReadedMap;
  }
}
