package com.swack.hcs.service;

import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.repository.RoomRepository;
import com.swack.hcs.util.AppConstants;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ルーム機能を実行するサービスクラス.
 * ルームの作成、参加、ユーザーの取得などの機能を提供します。
 */
@Transactional
@Service
public class RoomService {

  /** 部屋IDの接頭辞. */
  private static final String ROOM_ID_PREFIX = "R";

  /** 部屋IDの連番部分の桁数. */
  private static final int ROOM_ID_SEQ_LENGTH = 4;

  @Autowired
  private RoomRepository roomRepository;

  @Autowired
  private UserService userService;


  /**
   * ルーム名が既に登録済みかどうかを確認する.
   *
   * @param roomName ルーム名
   * @return 登録済みの場合はtrue
   */
  public boolean isRegistered(String roomName) {
    return roomRepository.existsByRoomName(roomName);
  }

  /**
   * 新しいルームを作成する.
   *
   * @param roomName      ルーム名
   * @param privated      非公開ルームかどうか
   * @param createdUserId 作成者のユーザID
   * @return 作成されたルーム情報
   */
  public Room createRoom(String roomName, boolean privated, String createdUserId) {
    String roomId = generateRoomId();
    Room room = new Room(roomId, roomName, createdUserId, false, privated, 1);
    roomRepository.insertRoom(room);
    roomRepository.insertJoinRoomUnconditionally(roomId, createdUserId);
    return room;
  }


  /**
   * 参加可能な公開ルーム一覧を取得する（自分が参加済みのものは除く）.
   *
   * @param userId ユーザID
   * @return 参加可能な公開ルームのリスト
   */
  public List<Room> getPublicRooms(String userId) {
    return roomRepository.getPublicRooms(userId);
  }

  /**
   * 指定されたルームに参加する.
   *
   * @param roomId 参加するルームID
   * @param userId 参加するユーザID
   * @return 参加できた場合はtrue、対象が公開ルームでない・存在しない場合はfalse
   */
  public boolean joinPublicRoom(String roomId, String userId) {
    return roomRepository.insertJoinRoomIfPublic(roomId, userId);
  }

  /**
   * 次のルームIDを採番する.
   *
   * @return 採番されたルームID
   */
  private String generateRoomId() {
    String maxRoomId = roomRepository.getMaxRoomId();
    int nextSeq = 1;
    if (maxRoomId != null && maxRoomId.length() == (1 + ROOM_ID_SEQ_LENGTH)) {
      nextSeq = Integer.parseInt(maxRoomId.substring(1)) + 1;
    }
    return String.format("%s%0" + ROOM_ID_SEQ_LENGTH + "d", ROOM_ID_PREFIX, nextSeq);
  }

  /**
   * 指定されたルームにユーザが既に参加しているか確認する.
   *
   * @param roomId ルームID
   * @param userId ユーザID
   * @return 既に参加している場合はtrue
   */
  public boolean isRoomJoined(String roomId, String userId) {
    return roomRepository.isRoomJoined(roomId, userId);
  }

  /**
   * 指定されたルーム名が既に存在するか確認する.
   *
   * @param roomName ルーム名
   * @return 登録済みの場合はtrue、それ以外はfalse
   */
  public boolean isRoomNameExists(String roomName) {
    return roomRepository.existsByRoomName(roomName);
  }

  /**
   * 指定されたユーザーが参加しているルームの一覧を取得する.
   *
   * @param userId ユーザーID
   * @return 指定されたユーザーが参加しているルームの一覧
   */
  public List<Room> getUserRooms(String userId) {
    return roomRepository.getUserRooms(userId);
  }

  /**
   * 指定されたユーザーが参加している直接チャットルームの一覧を取得する.
   *
   * @param userId ユーザーID
   * @return 指定されたユーザーが参加している直接チャットルームの一覧
   */
  public List<Room> getDirectRooms(String userId) {
    return roomRepository.getDirectRooms(userId);
  }

  /**
   * 指定されたルームにユーザーを招待する.
   * @param roomId 部屋ID
   * @param userIds 招待したユーザー（複数あることも考慮し、リスト形式）
   */
  public void inviteUsers(String roomId, List<String> userIds) {
    for (String userId : userIds) {
      roomRepository.insertJoinRoomUnconditionally(roomId, userId);
    }
  }

  /**
   * 指定されたユーザー以外のユーザー一覧を取得する.
   *
   * @param userId ユーザーID
   * @return 指定されたユーザー以外のユーザー一覧（リスト形式）
   */
  public List<UserData> getUsers(String userId) {
    return roomRepository.getUsers(userId);
  }

  /**
   * 指定されたルームに参加可能なユーザーの一覧を取得する.
   *
   * @param roomId 部屋ID
   * @return 指定されたルームに参加可能なユーザーの一覧
   */
  public List<UserData> getJoinableUsers(String roomId) {
    return roomRepository.getJoinableUsers(roomId);
  }

  /**
   * ダイレクトメッセージ用のルームを作成する.
   *
   * @param createdUserId 作成者のユーザーID
   * @param targetUserId  招待するユーザーのID（複数ある場合はカンマ区切り）
   * @return 作成されたルーム情報
   */
  public Room createDirectRoom(String createdUserId, String targetUserId) {
    String roomId = generateRoomId();

    String[] targets = targetUserId.split(",");
    StringBuilder names = new StringBuilder();
    names.append("P");
    names.append(createdUserId);
    int memberCount = 1;
    for (String target : targets) {
      names.append(",");
      names.append(target);
      memberCount++;
    }

    String roomName = names.toString();
    Room room = new Room(roomId, roomName, createdUserId, true, true, memberCount);
    roomRepository.insertRoom(room);
    roomRepository.insertJoinRoomUnconditionally(roomId, createdUserId); // 変更
    for (String target : targets) {
      roomRepository.insertJoinRoomUnconditionally(roomId, target); // 変更：ループで全員登録（既出バグも同時修正）
    }
    return room;
  }

  /**
   * 指定されたルームIDに基づいたダイレクトルーム情報を取得する.
   *
   * @param userId ユーザーId
   * @return ルーム情報
   */
  public List<UserData> getDirectUsers(String userId) {
    return roomRepository.getDirectUsers(userId);
  }

  /**
   * 指定されたユーザーがどのルームにも入っていない状態であるか検証
   *
   * @param userId ユーザーID
   *
   * @return 検証結果
   */
  public boolean isAllRoomsUnJoined(String userId) {
    boolean result = roomRepository.isAllRoomsUnJoined(userId);

    return result;
  }

  /**
   * 指定されたユーザーが参加しているルームから退会した場合、ルームから削除する.
   * @param userId ユーザーID
   * @return 成功可否
   */
  public boolean deleteJoinRoom(List<String> userIds) {
    for (String userId : userIds) {
      roomRepository.deleteJoinRoom(userId);
    }
    return true;
  }
}
