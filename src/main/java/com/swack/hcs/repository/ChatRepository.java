package com.swack.hcs.repository;

import com.swack.hcs.bean.ChatLog;
import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.StaredChatLog;
import com.swack.hcs.util.AppConstants;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * チャットリポジトリ
 */
@Repository
public class ChatRepository {

  @Autowired
  private NamedParameterJdbcTemplate jdbc;

  // パラメータなしでSQLを実行する場合はこちら
  @Autowired
  private JdbcTemplate jdbc_without_params;

  /**
   * チャットログリスト取得.
   *
   * @param roomId 部屋ID
   * @return チャットログリスト
   */
  public List<ChatLog> getChatlogList(String roomId) {
    final String sql = "SELECT CHATLOGID, U.USERID AS USERID, U.USERNAME AS USERNAME, U.USERIMGPATH AS USERIMGPATH, MESSAGE, CREATED_AT, C.DELETED AS DELETED FROM CHATLOG C JOIN USERS U ON C.USERID = U.USERID WHERE ROOMID = :roomId ORDER BY CREATED_AT ASC";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(sql, params);

    List<ChatLog> chatLogList = new ArrayList<ChatLog>();
    for (Map<String, Object> map : resultList) {
      int chatLogId = Integer.parseInt(String.valueOf(map.get("CHATLOGID")));
      String userId = (String) map.get("USERID");
      String userName = (String) map.get("USERNAME");
      String userImgPath = (String) map.get("USERIMGPATH");
      String message = (String) map.get("MESSAGE");
      Object createdAtObj = map.get("CREATED_AT");
      boolean deleted = (boolean) map.get("DELETED");

      // Timestamp型へ変換
      Timestamp createdAt;
      if (createdAtObj instanceof Timestamp) {
        createdAt = (Timestamp) createdAtObj;
      } else {
        createdAt = Timestamp.valueOf((String) createdAtObj);
      }

      // メッセージが削除されている場合、メッセージ内容を置き換える
      if (deleted) {
        message = "このメッセージは削除されました。";
      }

      ChatLog chatLog = new ChatLog(
          chatLogId,
          roomId,
          userId,
          userName,
          userImgPath,
          message,
          createdAt,
          deleted);
      chatLogList.add(chatLog);
    }

    return chatLogList;
  }

  /**
   * ルーム情報取得.
   *
   * @param roomId 部屋ID
   * @param userId ユーザID
   * @return ルーム情報
   */
  public Room getRoom(String roomId) {
    final String sqlGetRoom = "SELECT R.ROOMID, R.ROOMNAME, R.CREATEDUSERID, R.DIRECTED, R.PRIVATED, COUNT(*) AS MEMBER_COUNT FROM ROOMS R JOIN JOINROOM J ON R.ROOMID = J.ROOMID WHERE R.ROOMID = :roomId GROUP BY R.ROOMID, R.ROOMNAME, R.DIRECTED";

    Map<String, Object> paramsGetRoom = new HashMap<>();
    paramsGetRoom.put("roomId", roomId);

    List<Map<String, Object>> resultGetRoom = jdbc.queryForList(sqlGetRoom, paramsGetRoom);

    String roomName = "";
    String createdUserId = "";
    boolean directed = false;
    boolean privated = false;
    int memberCount = 0;
    for (Map<String, Object> map : resultGetRoom) {
      roomName = (String) map.get("ROOMNAME");
      createdUserId = (String) map.get("CREATEDUSERID");
      directed = (boolean) map.get("DIRECTED");
      privated = (boolean) map.get("PRIVATED");
      memberCount = Integer.parseInt(String.valueOf(map.get("MEMBER_COUNT")));
    }
    Room room = new Room(roomId, roomName, createdUserId, directed, privated, memberCount);

    return room;
  }

  /**
   * ダイレクト用の追加部屋情報取得.
   *
   * @param room   ルーム情報
   * @param userId ユーザID
   * @return ダイレクト用の追加部屋情報
   */
  public Room getDirect(Room room, String userId) {
    final String sql = "SELECT U.USERNAME AS ROOMNAME FROM JOINROOM R JOIN USERS U ON R.USERID = U.USERID WHERE R.USERID <> :userId AND ROOMID = :roomId";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    params.put("roomId", room.roomId());

    List<Map<String, Object>> resultGetDirectRoom = jdbc.queryForList(sql, params);

    String roomName = "";
    for (Map<String, Object> map : resultGetDirectRoom) {
      roomName = (String) map.get("ROOMNAME");
    }

    Room direct = new Room(
        room.roomId(),
        roomName,
        room.createdUserId(),
        true,
        true,
        2);

    return direct;
  }

  /**
   * ユーザが紐づくルーム情報リスト取得.
   *
   * @param userId ユーザID
   * @return ルーム情報リスト
   */
  public ArrayList<Room> getRoomList(String userId) {
    final String sql = "SELECT R.ROOMID, R.ROOMNAME, R.CREATEDUSERID, R.DIRECTED, R.PRIVATED FROM JOINROOM J JOIN ROOMS R ON J.ROOMID = R.ROOMID WHERE J.USERID = :userId AND R.DIRECTED = FALSE ORDER BY R.ROOMNAME ASC";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    List<Map<String, Object>> resultList = jdbc.queryForList(sql, params);

    ArrayList<Room> roomlist = new ArrayList<Room>();
    for (Map<String, Object> map : resultList) {
      String roomId = (String) map.get("ROOMID");
      String roomName = (String) map.get("ROOMNAME");
      String createdUserId = (String) map.get("CREATEDUSERID");
      boolean directed = (boolean) map.get("DIRECTED");
      boolean privated = (boolean) map.get("PRIVATED");
      roomlist.add(new Room(roomId, roomName, createdUserId, directed, privated, 0));
    }

    return roomlist;
  }

  /**
   * ユーザが紐づくダイレクトルーム情報リスト取得.
   *
   * @param userId ユーザID
   * @return ダイレクトルーム情報リスト
   */
  public ArrayList<Room> getDirectList(String userId) {
    final String sql = "SELECT R.ROOMID, U.USERNAME AS ROOMNAME FROM JOINROOM R JOIN USERS U ON R.USERID = U.USERID WHERE R.USERID <> :userId1 AND ROOMID IN (SELECT R.ROOMID FROM JOINROOM J JOIN ROOMS R ON J.ROOMID = R.ROOMID WHERE J.USERID = :userId2 AND R.DIRECTED = TRUE) ORDER BY R.USERID";

    Map<String, Object> params = new HashMap<>();
    params.put("userId1", userId);
    params.put("userId2", userId);

    List<Map<String, Object>> resultList = jdbc.queryForList(sql, params);

    ArrayList<Room> roomlist = new ArrayList<Room>();
    for (Map<String, Object> map : resultList) {
      String roomId = (String) map.get("ROOMID");
      String roomName = (String) map.get("ROOMNAME");
      roomlist.add(new Room(roomId, roomName));
    }

    return roomlist;
  }

  /**
   * チャットログ保存.
   *
   * @param roomId  部屋ID
   * @param userId  ユーザID
   * @param message メッセージ
   * @return 保存結果
   */
  public boolean saveChatlog(String roomId, String userId, String message) {
    final String sql = "INSERT INTO CHATLOG (CHATLOGID, ROOMID, USERID, MESSAGE, CREATED_AT) VALUES (nextval('CHATLOGID_SEQ'), :roomId, :userId, :message, CURRENT_TIMESTAMP)";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);
    params.put("userId", userId);
    params.put("message", message);

    int row = jdbc.update(sql, params);

    if (row != AppConstants.EXPECTED_UPDATE_COUNT) {
      // 更新件数が異常な場合
      throw new IncorrectResultSizeDataAccessException(
          "更新に失敗しました",
          AppConstants.EXPECTED_UPDATE_COUNT);
    }

    return true;
  }

  /**
   * メッセージにスターを付ける
   *
   * @param userId    スターを付けたユーザーのID
   * @param chatLogId スターを付ける先のチャットログID
   *
   * @return 保存結果
   */
  public boolean star(String userId, int chatLogId) {
    // ユーザーＩＤを取り出す
    // 取り出した後、新たにスターを付けたユーザーを末尾に連結して再度DBに格納
    String userIds = getStaredUserId(chatLogId);

    // ID連結 対象のメッセージにスターを付けたユーザーのID一覧
    StringBuilder ids = new StringBuilder();

    // 取り出したユーザーＩＤが空白でない場合
    if (userIds.length() > 1) {
      ids.append(userIds);
      ids.append(",");
      ids.append(userId);
    } else {
      ids.append(userId);
    }

    String newIds = ids.toString();

    // 対象のメッセージにスターを付けたユーザーのIDを保持
    final String SQL = "UPDATE chatlog SET stareduserid = :newIds WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("newIds", newIds);
    params.put("chatLogId", chatLogId);

    int row = jdbc.update(SQL, params);

    if (row != AppConstants.EXPECTED_UPDATE_COUNT) {
      // 更新件数が異常な場合
      throw new IncorrectResultSizeDataAccessException(
          "更新に失敗しました",
          AppConstants.EXPECTED_UPDATE_COUNT);
    }

    return true;
  }

  /**
   * 指定のメッセージに対してスターを付けたユーザーのIDを取得
   *
   * @param chatLogId チャットログID
   *
   * @return ユーザーID（複数ある場合はカンマ区切り、１つもない場合は空白文字）
   */
  public String getStaredUserId(int chatLogId) {
    final String SQL = "SELECT stareduserid FROM chatlog WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    String userIds = ""; // 複数のユーザーが同一のメッセージにスターを付けている可能性があるので複数形
    for (Map<String, Object> map : resultList) {
      userIds = (String) map.get("stareduserid");
    }

    return userIds;
  }

  /**
   * ユーザーごとの、スターの付いたメッセージを一覧表示
   *
   * @param userId ユーザーID
   *
   * @return チャットログリスト
   */
  public List<StaredChatLog> getStaredMessages(String userId) {
    // だれかがスターを付けたメッセージをすべて取得
    final String SQL = "SELECT CHATLOGID, U.USERID AS USERID, U.USERNAME AS USERNAME, U.USERIMGPATH AS USERIMGPATH, MESSAGE, CREATED_AT, C.STAREDUSERID FROM CHATLOG C JOIN USERS U ON C.USERID = U.USERID WHERE C.STAREDUSERID <> '' ORDER BY CREATED_AT ASC";

    List<Map<String, Object>> resultList = jdbc_without_params.queryForList(SQL);

    List<StaredChatLog> staredChatLogList = new ArrayList<StaredChatLog>();
    for (Map<String, Object> map : resultList) {
      String staredId = (String) map.get("STAREDUSERID");

      // スターを付けたユーザー一覧に、指定されたユーザーIDがあるか？
      if (!(staredId.contains(userId))) {
        continue;
      }

      int chatLogId = Integer.parseInt(String.valueOf(map.get("CHATLOGID")));
      String id = (String) map.get("USERID");
      String userName = (String) map.get("USERNAME");
      String userImgPath = (String) map.get("USERIMGPATH");
      String message = (String) map.get("MESSAGE");
      Object createdAtObj = map.get("CREATED_AT");

      // Timestamp型へ変換
      Timestamp createdAt;
      if (createdAtObj instanceof Timestamp) {
        createdAt = (Timestamp) createdAtObj;
      } else {
        createdAt = Timestamp.valueOf((String) createdAtObj);
      }

      StaredChatLog staredChatLog = new StaredChatLog(
          chatLogId,
          id,
          userName,
          userImgPath,
          message,
          createdAt);
      staredChatLogList.add(staredChatLog);
    }

    return staredChatLogList;
  }

  /**
   * メッセージに付けていたスターを削除
   *
   * @param userId    スターを付けたユーザーのID
   * @param chatLogId スターが付いていたチャットログID
   *
   * @return 保存結果
   */
  public boolean deleteStar(String userId, int chatLogId) {
    // まず、対象のメッセージに対してスターを付けているユーザー一覧を取得
    final String SQL_SELECT = "SELECT stareduserid FROM chatlog WHERE chatlogid = :chatLogId";

    Map<String, Object> selectParams = new HashMap<>();
    selectParams.put("chatLogId", chatLogId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL_SELECT, selectParams);

    String staredUserId = "";
    for (Map<String, Object> map : resultList) {
      staredUserId = (String) map.get("stareduserid");
    }

    // ユーザー一覧から、スターを削除したユーザーを取りのぞいてＤＢに再格納
    StringBuilder ids = new StringBuilder();
    String[] userIds = staredUserId.split(",");

    for (String id : userIds) {
      if (!(id.equals(userId))) {
        if (ids.isEmpty()) {
          ids.append(id);
        } else {
          ids.append(",");
          ids.append(id);
        }
      }
    }

    String newIds = ids.toString();

    final String SQL_UPDATE = "UPDATE chatlog SET stareduserid = :newIds WHERE chatlogid = :chatLogId";

    Map<String, Object> updateParams = new HashMap<>();
    updateParams.put("newIds", newIds);
    updateParams.put("chatLogId", chatLogId);

    int row = jdbc.update(SQL_UPDATE, updateParams);

    if (row != AppConstants.EXPECTED_UPDATE_COUNT) {
      // 更新件数が異常な場合
      throw new IncorrectResultSizeDataAccessException(
          "更新に失敗しました",
          AppConstants.EXPECTED_UPDATE_COUNT);
    }

    return true;

  }

  /**
   * メッセージの編集
   *
   * @param chatLogId チャットログID
   * @param userId    ユーザーID
   * @param message   新しいメッセージ内容
   *
   * @return 更新件数
   */
  public int updateMessage(Integer chatLogId, String userId, String message) {
    final String SQL = "UPDATE chatlog SET message = :message WHERE chatlogid = :chatLogId AND userid = :userId AND deleted = FALSE";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);
    params.put("userId", userId);
    params.put("message", message);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * 指定されたメッセージを論理削除する（DELETEではなくdeletedフラグをTRUEにする）.
   * 自分の投稿かつ未削除のメッセージのみが対象.
   *
   * @param chatLogId チャットログID
   * @param userId    ユーザーID
   * @return 更新された行数
   */
  public int deleteMessage(Integer chatLogId, String userId) {
    final String SQL = "UPDATE chatlog SET deleted = TRUE WHERE chatlogid = :chatLogId AND userid = :userId AND deleted = FALSE";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }
}
