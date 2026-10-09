package com.swack.hcs.repository;

import com.swack.hcs.bean.AdminUserData;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.util.AppConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

/**
 * ユーザー機能に関するDBアクセスを行う.
 */
@Repository
public class UserRepository {

  @Autowired
  private JdbcTemplate unNamedJdbc;

  @Autowired
  private NamedParameterJdbcTemplate jdbc;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * ログイン判定を実行.
   *
   * @param mailAddress メールアドレス
   * @param password    パスワード
   * @return ユーザーデータ（ログイン失敗時や、存在しない場合はnull）
   */
  public UserData login(String mailAddress, String password) {
    /** SQL ログインチェック */
    final String SQL_LOGIN = "SELECT PASSWORD FROM USERS WHERE MAILADDRESS = :mailAddress AND ENABLED = 'Y'";

    // パラメータを格納するためのマップを作成
    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    // データベースのクエリを実行し、結果を取得
    List<Map<String, Object>> resultList = jdbc.queryForList(SQL_LOGIN, params);

    if (resultList.size() != 1) {
      // ユーザーが存在しない場合
      return null;
    }

    // 入力されたパスワードとデータベースに保存されているハッシュを比較
    String storedPasswordHash = (String) resultList.get(0).get("PASSWORD");
    if (!passwordEncoder.matches(password, storedPasswordHash)) {
      // パスワードが一致しない場合
      return null;
    }

    // ユーザーが存在する場合
    UserData userData = selectOne(mailAddress);

    updateLoginedAt(userData.userId());

    return userData;
  }

  /**
   * メールアドレスに基づいたユーザー情報取得.
   *
   * @param mailAddress メールアドレス
   * @return ユーザー情報
   */
  public UserData selectOne(String mailAddress) {
    final String sql = "SELECT USERID, USERNAME, USERIMGPATH, ROLE FROM USERS WHERE MAILADDRESS = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(sql, params);

    UserData user = null;
    for (Map<String, Object> map : resultList) {
      String userId = (String) map.get("USERID");
      String userName = (String) map.get("USERNAME");
      String userImgPath = (String) map.get("USERIMGPATH");
      String role = (String) map.get("ROLE");
      user = new UserData(userId, userName, mailAddress, "********", userImgPath, role);
    }

    return user;
  }

  /**
   * ユーザーの登録
   *
   * @param userId      ユーザーID
   * @param userName    氏名
   * @param mailAddress メールアドレス
   * @param password    パスワード
   *
   * @return 更新された行数
   */
  public int save(String userId, String userName, String mailAddress, String password) {
    final String SQL_INSERT_ONE = "INSERT INTO users (userid, username, mailaddress, password, role, enabled) VALUES (:userId, :userName, :mailAddress, :password, 'USER', 'Y')";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    params.put("userName", userName);
    params.put("mailAddress", mailAddress);
    String passwordHash = passwordEncoder.encode(password);
    params.put("password", passwordHash);

    int updateRow = jdbc.update(SQL_INSERT_ONE, params);

    return updateRow;
  }

  /**
   * （ログイン試行回数カウント用）
   * ユーザー新規登録時、ログイン試行回数を保持するDBにも行を追加します。
   *
   * @param userId      ユーザーID
   * @param mailAddress メールアドレス
   *
   * @return 更新された行数
   */
  public int loginTrySave(String userId, String mailAddress) {
    final String SQL_INSERT_ONE = "INSERT INTO LOGINTRY VALUES (:userId, :mailAddress)";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    params.put("mailAddress", mailAddress);

    int updateRow = jdbc.update(SQL_INSERT_ONE, params);

    return updateRow;
  }

  /**
   * ログイン試行回数を取得
   *
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return ログイン試行回数（メールアドレスが一致するものがなく、１行も出なかった場合の戻り値は９９）
   */
  public int loginTrySelect(String mailAddress) {
  final String SQL = "SELECT trycount FROM logintry WHERE mailaddress = :mailAddress";

  Map<String, Object> params = new HashMap<>();
  params.put("mailAddress", mailAddress);

  List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

  if (resultList.isEmpty()) {
    return AppConstants.LOGIN_TRY_NOT_FOUND;
  }

  int tryCount = 0;
  for (Map<String, Object> map : resultList) {
    tryCount = Integer.parseInt(String.valueOf(map.get("trycount")));
  }

  return tryCount;
}

  /**
   * ログイン試行回数を更新
   *
   * @param tryCount    試行回数
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return 更新された行数
   */
  public int loginTryUpdate(int tryCount, String mailAddress) {
    final String SQL = "UPDATE logintry SET trycount = :tryCount WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("tryCount", tryCount);
    params.put("mailAddress", mailAddress);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * ログイン試行回数をリセット
   *
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return 更新された行数
   */
  public int loginTryReset(String mailAddress) {
    final String SQL = "UPDATE logintry SET trycount = 0 WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * （ログインするときだけに使用）
   * 管理者であるかチェック
   *
   * @param mailAddress メールアドレス
   *
   * @return 管理者ならADMIN、そうでなければUSER、DBとメールアドレスが一致するものがなく、１行も出なかった場合はUNKNOWN
   */
  public String isAdminOnLogin(String mailAddress) {
    final String SQL = "SELECT role FROM logintry WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    // DBとメールアドレスが一致するものがなく、１行も出なかった場合
    if (resultList.size() == 0) {
      return "UNKNOWN";
    }

    String role = "";
    for (Map<String, Object> map : resultList) {
      role = (String) map.get("role");
    }

    return role;
  }

  /**
   * ユーザー新規登録時の、登録済であるか確認
   *
   * @param mailAddress 登録時に入力されたメールアドレス
   *
   * @return SQLを実行したときに取得された行数(0 or 1)
   */
  public int userDupticalCheck(String mailAddress) {
    final String SQL_DUPTICAL_CHECK = "SELECT mailaddress FROM users WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL_DUPTICAL_CHECK, params);

    if (resultList.size() == 0) {
      // クエリの結果が０件
      return 0;
    }

    // クエリの結果が１件
    return 1;
  }

  /**
   * 指定のユーザーのログイン状態を保持
   *
   * @param userId ユーザーID
   *
   * @return 更新された行数
   */
  public int loginStore(String userId) {
    final String SQL = "UPDATE users SET loginstored = TRUE WHERE userid = :userId";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * ログイン状態が保持されているか検証
   *
   * @return 保持されていればtrue、保持されていなければfalse
   */
  public boolean isLoginStored() {
    final String SQL = "SELECT mailaddress, password FROM users WHERE loginstored = TRUE";

    List<Map<String, Object>> resultList = unNamedJdbc.queryForList(SQL);

    if (resultList.size() == 0) {
      // クエリの結果が０件（保持されていない）
      return false;
    }

    // クエリの結果が１件（保持されている）
    return true;

  }

  public String selectMaxUserId() {
    final String SQL = "SELECT MAX(userid) AS maxUserId FROM users";

    List<Map<String, Object>> resultList = unNamedJdbc.queryForList(SQL);

    if (resultList.size() == 0) {
      // クエリの結果が０件
      return null;
    }

    // クエリの結果が１件
    String maxUserId = (String) resultList.get(0).get("maxUserId");

    return maxUserId;
  }

  /**
   * 最終ログイン日時を更新
   *
   * @param userId ユーザーID
   *
   * @return 更新された行数
   */
  public int updateLoginedAt(String userId) {
    final String SQL = "UPDATE users SET logined_at = CURRENT_TIMESTAMP WHERE userid = :userId";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * 指定されたユーザーIDに対応するユーザー名を取得する.
   *
   * @param userId ユーザーID
   * @return ユーザー名
   */
  public String selectUserName(String userId) {
    final String SQL = "SELECT USERNAME FROM USERS WHERE USERID = :userId";
    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    return jdbc.queryForObject(SQL, params, String.class);
  }

  /**
   * アカウントロック
   *
   * @param mailAddress メールアドレス
   *
   * @return 更新された行数
   */
  public int accountLock(String mailAddress) {
    final String SQL = "UPDATE users SET locked = 'Y' WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * 最終ログインから３週間経過しているか検証
   *
   * @param mailAddress メールアドレス
   *
   * @return 検証結果
   */
  public boolean isLoginWeekCheck(String mailAddress) {
    // 本日の日付から最終ログイン日の差を求める
    final String SQL = "SELECT CURRENT_DATE - logined_at AS weeks FROM users WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    int weeks = 0;
    for (Map<String, Object> map : resultList) {
      weeks = Integer.parseInt(String.valueOf(map.get("weeks")));
    }

    // 最終ログイン日から３週間（２１日）経過しているか？
    if (weeks >= 21) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * ロックされたアカウントでログインしようとしていないか検証
   *
   * @param mailAddress メールアドレス
   *
   * @return 入力されたメールアドレスの行がロックされているならtrue、そうでなければfalse
   */
  public boolean isLocked(String mailAddress) {
    final String SQL = "SELECT LOCKED FROM users WHERE mailaddress = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    String locked = "";
    for (Map<String, Object> map : resultList) {
      locked = (String) map.get("locked");
    }

    if (locked.equals("Y")) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * 最終ログイン日を更新
   *
   * @param userId ユーザーＩＤ
   *
   * @return 更新された行数
   */
  public int loginedAtUpdate(String userId) {
    final String SQL = "UPDATE users SET logined_at = CURRENT_DATE WHERE userid = :userId";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * （管理者専用）管理者以外で登録されているユーザー一覧を取得
   *
   * @return 管理者以外で登録されているユーザー一覧（リスト形式）
   */
  public List<AdminUserData> getNotAdminUsers() {
    final String SQL = "SELECT userid, username FROM users WHERE role <> 'ADMIN' AND enabled = 'Y'";

    List<Map<String, Object>> resultList = unNamedJdbc.queryForList(SQL);

    List<AdminUserData> users = new ArrayList<>();
    for (Map<String, Object> map : resultList) {
      String userId = (String) map.get("userid");
      String userName = (String) map.get("username");

      AdminUserData adminUserData = new AdminUserData(userId, userName);
      users.add(adminUserData);
    }

    return users;
  }

  /**
   * （管理者専用）指定したユーザーを強制退会
   * 論理削除
   *
   * @param userId ユーザーＩＤ
   *
   * @return 更新された行数
   */
  public int adminUserDelete(String userId) {
    final String SQL = "UPDATE users SET enabled = 'N' WHERE userid = :userId AND role <> 'ADMIN'";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * （管理者専用）現在アカウントロックがかかっている（locked = 'Y'）ユーザーを取得
   *
   * @return locked = 'Y' のユーザー一覧（リスト形式）
   */
  public List<AdminUserData> getNowLockedUsers() {
    final String SQL = "SELECT userid, username FROM users WHERE locked = 'Y' AND role <> 'ADMIN' AND enabled = 'Y'";

    List<Map<String, Object>> resultList = unNamedJdbc.queryForList(SQL);

    List<AdminUserData> nowLockedUsers = new ArrayList<>();
    for (Map<String, Object> map : resultList) {
      String userId = (String) map.get("userid");
      String userName = (String) map.get("username");

      AdminUserData adminUserData = new AdminUserData(userId, userName);
      nowLockedUsers.add(adminUserData);
    }

    return nowLockedUsers;
  }

  /**
   * （管理者専用）アカウントロック解除
   * users テーブルの指定されたユーザーIDの行のlocked 列を 'N' にします。
   *
   * @param userId ユーザーID
   *
   * @return 更新された行数
   */
  public int accountUnlock(String userId) {
    final String SQL = "UPDATE users SET locked = 'N' WHERE userid = :userId";

    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);

    int updateRow = jdbc.update(SQL, params);

    return updateRow;
  }

  /**
   * 指定されたユーザーIDに基づいたユーザーのパスワードハッシュを取得する.
   *
   * @param userId ユーザーID
   * @return ユーザーのパスワードハッシュ
   */
  public String getUserPasswordHash(String userId) {
    final String SQL = "SELECT PASSWORD FROM USERS WHERE USERID = :userId";
    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    return jdbc.queryForObject(SQL, params, String.class);
  }

  /**
   * 指定されたユーザーIDのパスワードを更新する.
   *
   * @param userId   ユーザーID
   * @param password 新しいパスワード
   * @return 更新された行数
   */
  public int updatePassword(String userId, String password) {
    final String SQL = "UPDATE USERS SET PASSWORD = :password WHERE USERID = :userId";
    Map<String, Object> params = new HashMap<>();
    String newPasswordHash = passwordEncoder.encode(password);
    params.put("userId", userId);
    params.put("password", newPasswordHash);
    int updateRow = jdbc.update(SQL, params);
    return updateRow;
  }

  /**
   * 指定されたユーザーが有効な状態であるか検証する.
   *
   * @param userId ユーザーID
   * @return 有効な状態であればtrue、無効な状態であればfalse
   */
  public boolean isUserEnabled(String userId) {
    final String SQL = "SELECT ENABLED FROM USERS WHERE USERID = :userId";
    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    String enabled = jdbc.queryForObject(SQL, params, String.class);
    return "Y".equals(enabled);
  }

  /**
   * 指定されたメールアドレスが有効な状態であるか検証する.
   * @param mailAddress メールアドレス
   * @return 有効な状態であればtrue、無効な状態であればfalse
   */
  public boolean isEnabledByMailAddress(String mailAddress) {
    final String SQL = "SELECT ENABLED FROM USERS WHERE MAILADDRESS = :mailAddress";

    Map<String, Object> params = new HashMap<>();
    params.put("mailAddress", mailAddress);

    List<Map<String, Object>> resultList = jdbc.queryForList(SQL, params);

    String enabled = "";
    for (Map<String, Object> map : resultList) {
      enabled = (String) map.get("ENABLED");
    }

    return "Y".equals(enabled);
  }

  /**
   * 指定されたユーザーIDに基づいたユーザーのメールアドレスを取得する.
   *
   * @param userId ユーザーID
   * @return ユーザーのメールアドレス
   */
  public String selectMailAddress(String userId) {
    final String SQL = "SELECT MAILADDRESS FROM USERS WHERE USERID = :userId";
    Map<String, Object> params = new HashMap<>();
    params.put("userId", userId);
    return jdbc.queryForObject(SQL, params, String.class);
  }
}
