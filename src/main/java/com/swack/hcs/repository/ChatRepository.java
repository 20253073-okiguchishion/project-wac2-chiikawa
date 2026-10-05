package com.swack.hcs.repository;

import com.swack.hcs.bean.ChatLog;
import com.swack.hcs.bean.ChatUnReaded;
import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.StaredChatLog;
import com.swack.hcs.bean.IsStared;
import com.swack.hcs.bean.LookOrReadedButton;
import com.swack.hcs.bean.MustLook;
import com.swack.hcs.bean.MustLookCount;
import com.swack.hcs.bean.ReactionSummary;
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

  private final RoomRepository roomRepository;

  private final UserRepository userRepository;

  @Autowired
  private NamedParameterJdbcTemplate jdbc;

  // パラメータなしでSQLを実行する場合はこちら
  @Autowired
  private JdbcTemplate jdbc_without_params;

  ChatRepository(UserRepository userRepository, RoomRepository roomRepository) {
    this.userRepository = userRepository;
    this.roomRepository = roomRepository;
  }

  /**
   * チャットログリスト取得.
   *
   * @param roomId 部屋ID
   * @return チャットログリスト
   */
  public List<ChatLog> getChatlogList(String roomId) {
    final String sql = "SELECT CHATLOGID, U.USERID AS USERID, U.USERNAME AS USERNAME, U.USERIMGPATH AS USERIMGPATH, MESSAGE, CREATED_AT, DELETED FROM CHATLOG C JOIN USERS U ON C.USERID = U.USERID WHERE ROOMID = :roomId ORDER BY CREATED_AT ASC";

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

    // ダイレクトの場合、ルーム名は相手のユーザー名（例：情報花子）
    // 複数人とのダイレクトチャットの場合は、自分以外のすべてのメンバーのユーザー名（例：情報花子,情報三郎）
    StringBuilder name = new StringBuilder();
    int memberCount = 1;
    for (Map<String, Object> map : resultGetDirectRoom) {
      String userName = (String) map.get("ROOMNAME");
      if (name.isEmpty()) {
        name.append(userName);
      } else {
        name.append(",");
        name.append(userName);
      }

      memberCount++;
    }

    String roomName = name.toString();

    Room direct = new Room(
        room.roomId(),
        roomName,
        room.createdUserId(),
        true,
        true,
        memberCount);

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
      String roomIdSave = "";

      // （余分な処理防止）取り出したルームIDの１つ前のIDと一致していたら、ループを抜ける
      if (roomId.equals(roomIdSave)) {
        break;
      }

      StringBuilder name = new StringBuilder();
      for (int i = 0; i < resultList.size(); i++) {
        String userName = (String) map.get("ROOMNAME");
        if (name.isEmpty()) {
          name.append(userName);
        } else {
          name.append(",");
          name.append(userName);
        }

      }

      String roomName = name.toString();
      roomlist.add(new Room(roomId, roomName));
      roomIdSave = roomId;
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
    final String sql = "INSERT INTO CHATLOG (CHATLOGID, ROOMID, USERID, MESSAGE, CREATED_AT, UNREADEDUSERID) VALUES (nextval('CHATLOGID_SEQ'), :roomId, :userId, :message, CURRENT_TIMESTAMP, :unReadedUserId)";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);
    params.put("userId", userId);
    params.put("message", message);

    // チャットしたユーザー以外のすべてのユーザーに未読フラグを付ける
    String otherIds = selectOtherUsers(roomId, userId);
    params.put("unReadedUserId", otherIds);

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
   * 自分以外のすべてのメンバーのユーザーIDを取得（ダイレクトルームの場合は、相手となるユーザーIDを取得）
   *
   * @param roomId 「自分」の所属する部屋ID
   * @param userId 「自分」のユーザーID
   *
   * @return 「自分」以外のすべてのユーザーID
   */
  public String selectOtherUsers(String roomId, String userId) {
    // ダイレクトルームか？
    boolean directed = isDirect(roomId);

    if (!directed) {
      // グループルーム
      final String SQL_GROUP = "SELECT userid FROM joinroom WHERE roomid = :roomId AND userid <> :userId";

      Map<String, Object> params = new HashMap<>();
      params.put("roomId", roomId);
      params.put("userId", userId);

      List<Map<String, Object>> resultList = jdbc.queryForList(SQL_GROUP, params);
      StringBuilder ids = new StringBuilder();

      for (Map<String, Object> map : resultList) {
        String id = (String) map.get("userid");

        if (ids.isEmpty()) {
          ids.append(id);
        } else {
          ids.append(",");
          ids.append(id);
        }
      }

      String otherIds = ids.toString();
      return otherIds;
    } else {
      // ダイレクトルーム
      final String SQL_DIRECT = "SELECT userid FROM joinroom WHERE roomid = :roomId AND userid <> :userId";

      Map<String, Object> params = new HashMap<>();
      params.put("roomId", roomId);
      params.put("userId", userId);

      List<Map<String, Object>> resultList = jdbc.queryForList(SQL_DIRECT, params);
      StringBuilder ids = new StringBuilder();
      for (Map<String, Object> map : resultList) {
        String id = (String) map.get("userid");
        if (ids.isEmpty()) {
          ids.append(id);
        } else {
          ids.append(",");
          ids.append(id);
        }

      }

      String pair_id = ids.toString();
      return pair_id;
    }
  }

  /**
   * （未読フラグ用）「自分」の所属する部屋がダイレクトルームであるか検証
   *
   * @param roomId 「自分」の所属する部屋ID
   *
   * @return ダイレクトならtrue、グループならfalse
   */
  public boolean isDirect(String roomId) {
    final String SQL = "SELECT directed FROM rooms WHERE roomid = :roomId";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);
    boolean directed = false;
    for (Map<String, Object> map : resultList) {
      directed = (boolean) map.get("directed");
    }

    return directed;
  }

  /**
   * ユーザーごと、ルームごとの未読のメッセージ数をカウント
   *
   * @param userId ユーザーID
   *
   * @return ユーザーごと、ルームごとの未読のメッセージ数（リスト形式）
   */
  public List<ChatUnReaded> unReadedCount(String userId) {
    final String SQL = "SELECT J.ROOMID, COUNT(C.CHATLOGID) AS CNT FROM JOINROOM J LEFT JOIN CHATLOG C ON C.ROOMID = J.ROOMID AND C.DELETED = FALSE AND :userId = ANY(string_to_array(COALESCE(C.UNREADEDUSERID, ''), ',')) WHERE J.USERID = :userId GROUP BY J.ROOMID";

      Map<String, Object> params = new HashMap<>();
      params.put("userId", userId);

      List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

      List<ChatUnReaded> chatUnReadedList = new ArrayList<>();
      for (Map<String, Object> map : resultList) {

        String roomId = (String) map.get("ROOMID");
        int count = Integer.parseInt(String.valueOf(map.get("CNT")));

        chatUnReadedList.add(new ChatUnReaded(userId, roomId, count));
      }

    return chatUnReadedList;
  }

  /**
   * 部屋ID一覧を取得
   *
   * @return 部屋ID一覧
   */
  public String getAllRoomIds() {
    final String SQL = "SELECT DISTINCT roomid FROM chatlog";

    List<Map<String, Object>> resultList = jdbc_without_params.queryForList(SQL);
    StringBuilder rooms = new StringBuilder();
    for (Map<String, Object> map : resultList) {
      String roomid = (String) map.get("roomid");
      if (rooms.isEmpty()) {
        rooms.append(roomid);
      } else {
        rooms.append(",");
        rooms.append(roomid);
      }
    }

    String roomList = rooms.toString();
    return roomList;
  }

  /**
   * 未読フラグを削除
   *
   * @param roomId 部屋ID
   * @param userId ユーザーID
   *
   * @return 保存結果
   */
  public boolean deleteUnReaded(String roomId, String userId) {
    final String SQL_SELECT = "SELECT chatlogid, unreadeduserid FROM chatlog WHERE roomid = :roomId";

    Map<String, Object> params_select = new HashMap<>();
    params_select.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL_SELECT, params_select);

    // 未読フラグのあるユーザー一覧から、見たユーザーのIDを除いて再編成
    StringBuilder userIds = new StringBuilder();
    for (Map<String, Object> map : resultList) {
      String unReadedUsers = (String) map.get("unreadeduserid");

      if (unReadedUsers == null || unReadedUsers.isBlank() || unReadedUsers.isEmpty()) {
        continue;
      }

      if (!(unReadedUsers.contains(userId))) {
        continue;
      }

      String[] ids = unReadedUsers.split(",");
      for (String id : ids) {

        if (id.equals(userId)) {
          continue;
        } else {

          if (userIds.isEmpty()) {
            userIds.append(id);
          } else {
            userIds.append(",");
            userIds.append(id);
          }

        }

      }
      String newIds = userIds.toString();

      // 未読フラグのあるユーザー一覧が変わった行
      int chatLogId = Integer.parseInt(String.valueOf(map.get("chatlogid")));

      // 未読フラグのあるユーザー一覧を更新
      final String SQL_UPDATE = "UPDATE chatlog SET unreadeduserid = array_to_string( array_remove(string_to_array(COALESCE(unreadeduserid, ''), ','), :userId), ',') WHERE roomid = :roomId AND :userId = ANY(string_to_array(COALESCE(unreadeduserid, ''), ','))";

      Map<String, Object> params_update = new HashMap<>();
      params_update.put("newIds", newIds);
      params_update.put("chatLogId", chatLogId);

      int updateRow = jdbc.update(SQL_UPDATE, params_update);

      if (updateRow != AppConstants.EXPECTED_UPDATE_COUNT) {
        return false;
      }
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
    if (!(userIds.isBlank() || userIds.isEmpty())) {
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

      if (userIds.isBlank() || userIds.isEmpty()) {
        userIds = "";
      }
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
    final String SQL = "SELECT CHATLOGID, U.USERID AS USERID, U.USERNAME AS USERNAME, U.USERIMGPATH AS USERIMGPATH, MESSAGE, CREATED_AT, C.STAREDUSERID, C.DELETED FROM CHATLOG C JOIN USERS U ON C.USERID = U.USERID WHERE C.STAREDUSERID <> '' ORDER BY CREATED_AT ASC";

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

      StaredChatLog staredChatLog = new StaredChatLog(
          chatLogId,
          id,
          userName,
          userImgPath,
          message,
          createdAt,
          deleted);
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
   * 現在ログイン中のユーザーが、アクセス中のルームの各チャットに対してスターをつけているか検証
   *
   * @param roomId 部屋ID
   * @param userId ユーザーID
   *
   * @return 検証結果（ユーザーID,チャットID,検証結果のデータセット・リスト形式）
   */
  public List<IsStared> staredCheck(String roomId, String userId) {
    final String SQL = "SELECT chatlogid, stareduserid FROM chatlog WHERE roomid = :roomId";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    List<IsStared> isStaredList = new ArrayList<>();
    for (Map<String, Object> map : resultList) {
      // ルームごとに、チャットIDの昇順に、スターを付けたユーザー一覧を取りだす
      String staredUserId = (String) map.get("stareduserid");
      int chatLogId = Integer.parseInt(String.valueOf(map.get("chatlogid")));
      boolean stared = true; // そのユーザーがスターをつけていれば true

      if (staredUserId.isBlank() || staredUserId.isEmpty()) {
        stared = false;
      } else {

        // 取り出したユーザー一覧の中に、指定されたユーザーIDはあるか？
        if (!(staredUserId.contains(userId))) {
          stared = false;
        }

      }

      IsStared isStared = new IsStared(userId, chatLogId, stared);
      isStaredList.add(isStared);

    }

    return isStaredList;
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
   * 管理者権限でメッセージを更新する
   *
   * @param chatLogId チャットログID
   * @param message   新しいメッセージ内容
   * @return 更新された行数
   */
  public int updateMessageAsAdmin(Integer chatLogId, String message) {
    final String SQL = "UPDATE chatlog SET message = :message WHERE chatlogid = :chatLogId AND deleted = FALSE";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);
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

  /**
   * 管理者権限でメッセージを論理削除する（deletedフラグをTRUEにする）.
   * 投稿者は問わないが、削除済みのメッセージは対象外.
   *
   *
   * @param chatLogId チャットログID
   * @return 更新された行数
   */
  public int deleteMessageAsAdmin(Integer chatLogId) {
    final String SQL = "UPDATE chatlog SET deleted = TRUE WHERE chatlogid = :chatLogId AND deleted = FALSE";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

  /**
   * 指定されたメッセージに対するリアクションを削除する.
   *
   * @param chatLogId    チャットログID
   * @param userId       ユーザーID
   * @param reactionType リアクションの種類
   * @return 更新された行数
   */
  public int deleteReaction(Integer chatLogId, String userId, String reactionType) {
    final String SQL = "DELETE FROM REACTION WHERE chatlogid = :chatLogId AND userid = :userId AND reactiontype = :reactionType";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);
    params.put("userId", userId);
    params.put("reactionType", reactionType);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

  /**
   * 指定されたメッセージに対するリアクションを追加する.
   *
   * @param chatLogId    チャットログID
   * @param userId       ユーザーID
   * @param reactionType リアクションの種類
   * @return 更新された行数
   */
  public int insertReaction(Integer chatLogId, String userId, String reactionType) {
    final String SQL = "INSERT INTO reaction (reactionid, chatlogid, userid, reactiontype, created_at) "
        + "SELECT NEXTVAL('REACTIONID_SEQ'), C.CHATLOGID, :userId, :reactionType, CURRENT_TIMESTAMP "
        + "FROM chatlog C "
        + "WHERE C.CHATLOGID = :chatLogId AND C.DELETED = FALSE "
        + "AND C.ROOMID IN (SELECT ROOMID FROM JOINROOM WHERE USERID = :userId) "
        + "ON CONFLICT (CHATLOGID, USERID, REACTIONTYPE) DO NOTHING";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);
    params.put("userId", userId);
    params.put("reactionType", reactionType);

    int insertRow = jdbc.update(SQL, params);
    return insertRow;
  }

  /**
   * 指定されたルーム内の各チャットに対するリアクションの集計を取得する.
   * @param roomId ルームID
   * @param userId ユーザーID
   * @return リアクションの集計情報
   */
  public Map<Integer, List<ReactionSummary>> getReactionMap(String roomId, String userId) {
    final String SQL = "SELECT R.CHATLOGID, R.REACTIONTYPE, COUNT(*) AS CNT, BOOL_OR(R.USERID = :userId) AS MINE FROM REACTION R JOIN CHATLOG C ON R.CHATLOGID = C.CHATLOGID WHERE C.ROOMID = :roomId AND C.DELETED = FALSE GROUP BY R.CHATLOGID, R.REACTIONTYPE ORDER BY R.CHATLOGID, R.REACTIONTYPE";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);
    params.put("userId", userId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    Map<Integer, List<ReactionSummary>> reactionMap = new HashMap<>();
    for (Map<String, Object> map : resultList) {
      int chatLogId = Integer.parseInt(String.valueOf(map.get("CHATLOGID")));
      String reactionType = (String) map.get("REACTIONTYPE");
      int reactionCount = Integer.parseInt(String.valueOf(map.get("CNT")));
      boolean isReactedByUser = (boolean) map.get("MINE");

      ReactionSummary reactionSummary = new ReactionSummary(reactionType, reactionCount, isReactedByUser);

      reactionMap.computeIfAbsent(chatLogId, k -> new ArrayList<>()).add(reactionSummary);
    }

    return reactionMap;
  }

  /**
   * 現在アクセスしているルーム内の各チャットにおいて、現在ログイン中のユーザーのものであるか検証
   *
   * @param roomId 部屋ＩＤ
   * @param userId ユーザーＩＤ
   *
   * @return チャットＩＤと検証結果のデータセット（リスト形式）
   */
  public List<LookOrReadedButton> isMyChat(String roomId, String userId) {
    final String SQL = "SELECT chatlogid, userid FROM chatlog WHERE roomId = :roomId";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    List<LookOrReadedButton> lookOrReadedButtonList = new ArrayList<>();
    for (Map<String, Object> map : resultList) {
      int chatLogId = Integer.parseInt(String.valueOf(map.get("chatlogid")));
      String id = (String) map.get("userid");

      boolean myChat = false;
      if (id.equals(userId)) {
        myChat = true;
      }

      LookOrReadedButton lookOrReadedButton = new LookOrReadedButton(chatLogId, myChat);
      lookOrReadedButtonList.add(lookOrReadedButton);
    }

    return lookOrReadedButtonList;
  }

  /**
   * メッセージの「見れよ」フラグをON (lookme を true に変更)
   *
   * @param chatLogId チャットログID
   *
   * @return 更新された行数
   */
  public int lookmeFlgOn(int chatLogId) {
    final String SQL = "UPDATE chatlog SET lookme = true WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

  /**
   * メッセージを投稿したユーザーが「見れよ」をマークすると自分以外のすべてのメンバーに確認義務が発生します。
   * そのため、「見たよ」をマークしていないユーザー一覧をDBに格納します。
   *
   * @param chatLogId チャットID
   * @param roomId    部屋ID
   * @param userId    ユーザーID
   *
   * @return 更新された行数
   */
  public int unLookedInsert(int chatLogId, String roomId, String userId) {
    // 自分以外のすべてのユーザーを取り出す
    String otherUserIds = selectOtherUsers(roomId, userId);

    final String SQL = "UPDATE chatlog SET unlooked = :otherUserIds WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("otherUserIds", otherUserIds);
    params.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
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
    final String SQL = "SELECT chatlogid, lookme, unlooked FROM chatlog WHERE roomid = :roomId";

    Map<String, Object> params = new HashMap<>();
    params.put("roomId", roomId);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    List<MustLook> mustLookList = new ArrayList<>();
    for (Map<String, Object> map : resultList) {
      int chatLogId = Integer.parseInt(String.valueOf(map.get("chatlogid")));
      boolean lookme = (boolean) map.get("lookme");
      String unlooked = "";
      boolean mustFlg = false;

      if (lookme) {

        unlooked = (String) map.get("unlooked");
        if (unlooked.contains(userId)) {
          mustFlg = true;
        }

      }

      MustLook mustLook = new MustLook(userId, chatLogId, mustFlg);
      mustLookList.add(mustLook);
    }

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
    // すべての部屋ＩＤを取得
    String roomIds = getAllRoomIds();

    // 部屋IDの分だけ繰り返す
    String[] ids = roomIds.split(",");
    List<MustLookCount> mustLookCountList = new ArrayList<>();
    for (String roomId : ids) {
      final String SQL = "SELECT roomid, lookme, unlooked FROM chatlog WHERE roomid = :roomId";

      Map<String, Object> params = new HashMap<>();
      params.put("roomId", roomId);

      List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);
      int count = 0;
      for (Map<String, Object> map : resultList) {
        String id = (String) map.get("roomid");
        boolean lookme = (boolean) map.get("lookme");
        String unLooked = "";

        if (lookme) {

          unLooked = (String) map.get("unlooked");
          if (unLooked.contains(userId)) {
            count++;
          }

        }

      }

      MustLookCount mustLookCount = new MustLookCount(userId, roomId, count);
      mustLookCountList.add(mustLookCount);
    }

    return mustLookCountList;
  }

  /**
   * 「見たよ」をマークしていないユーザー一覧から、マークしたユーザーIDを削除
   *
   * @param chatLogId チャットID
   * @param userId ユーザーID
   *
   * @return 更新された行数
   */
  public int lookedAndDelete(int chatLogId, String userId) {
    // まず、マークしていないユーザー一覧を取り出す
    final String SQL_SELECT = "SELECT unlooked FROM chatlog WHERE chatlogid = :chatLogId";

    Map<String, Object> params_select = new HashMap<>();
    params_select.put("chatLogId", chatLogId);

    // ユーザーID一覧から、マークしたIDを取りのぞく
    List<Map<String, Object>> resultList = jdbc.queryForList(SQL_SELECT, params_select);
    StringBuilder userIds = new StringBuilder();
    for (Map<String, Object> map : resultList) {
      String unLooked = (String) map.get("unlooked");

      String[] ids = unLooked.split(",");
      for (String id : ids) {

        if (id.equals(userId)) {
          continue;
        } else {

          if (userIds.isEmpty()) {
            userIds.append(id);
          } else {
            userIds.append(",");
            userIds.append(id);
          }

        }

      }

    }

    String newIds = userIds.toString();

    // 取りのぞいたら、DBに再格納
    final String SQL_UPDATE = "UPDATE chatlog SET unlooked = :newIds WHERE chatlogid = :chatLogId";

    Map<String, Object> params_update = new HashMap<>();
    params_update.put("newIds", newIds);
    params_update.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL_UPDATE, params_update);
    return updateRow;
  }

  /**
   * メッセージの「見れよ」フラグをOFF (lookme を false に変更)
   *
   * @param chatLogId チャットログID
   *
   * @return 更新された行数
   */
  public int lookmeFlgOff(int chatLogId) {
    final String SQL = "UPDATE chatlog SET lookme = false WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

  /**
   * 「見れよ」フラグをOFFにすると、自動的にそのフラグがOFFにされたメッセージの、他ユーザーの確認義務もなくなります。
   * それに伴い、chatlog表のunlooked列の、チャットＩＤに対応する行を空白にします。
   * （投稿者がメッセージを削除した場合も、確認義務が消えるためこのメソッドが動作し、対応する箇所が空白になります。）
   *
   * @param chatLogId チャットＩＤ
   *
   * @return 更新された行数
   */
  public int flgOffAndDelete(int chatLogId) {
    final String SQL = "UPDATE chatlog SET unlooked = '' WHERE chatlogid = :chatLogId";

    Map<String, Object> params = new HashMap<>();
    params.put("chatLogId", chatLogId);

    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

}
