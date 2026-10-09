package com.swack.hcs.service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties.Admin;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.swack.hcs.bean.AdminUserData;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.repository.UserRepository;
import com.swack.hcs.util.AppConstants;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * ユーザー機能を実行するサービスクラス.
 * ユーザーの登録、情報の取得、パスワードの更新などを行います。
 */
@Transactional
@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * 指定されたメールアドレスに基づいたユーザー情報取得.
   *
   * @param mailAddress ユーザーのメールアドレス
   * @return 対応するユーザー情報。存在しない場合はnullを返します。
   */
  public UserData getUser(String mailAddress) {
    return userRepository.selectOne(mailAddress);
  }

  /**
   * ユーザーの新規登録
   * このとき、ログイン試行回数を保持するDBにも行を追加します。
   *
   * @param userName    氏名
   * @param mailAddress メールアドレス
   * @param password    パスワード
   *
   * @return 登録に成功した場合はtrue、失敗した場合はfalse
   */
  public boolean insert(String userName, String mailAddress, String password) {
    String userId = createUserId();
    int updateRow1 = userRepository.save(userId, userName, mailAddress, password); // ユーザーテーブルに追加
    int updateRow2 = loginTrySave(userId, mailAddress); // ログイン試行回数を保持するテーブルに追加

    if (updateRow1 != AppConstants.EXPECTED_UPDATE_COUNT) {
      return false;
    }

    if (updateRow2 != AppConstants.EXPECTED_UPDATE_COUNT) {
      return false;
    }

    return true;
  }

  /**
   * （ログイン試行回数カウント用）
   * ユーザー新規登録時、ログイン試行回数を保持するDBにも行を追加します。
   * （ログインに連続５回失敗した場合は、当該ユーザーに対しアカウントロックがかかるよう、このDBで制御します。）
   *
   * @param userId      ユーザーID
   * @param mailAddress メールアドレス
   *
   * @return 処理の結果
   */
  public int loginTrySave(String userId, String mailAddress) {
    int rows = userRepository.loginTrySave(userId, mailAddress);

    return rows;
  }

  /**
   * ログイン試行回数を取得
   *
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return ログイン試行回数（メールアドレスが一致するものがなく、１行も出なかった場合の戻り値は９９）
   */
  public int loginTrySelect(String mailAddress) {
    int tryCount = userRepository.loginTrySelect(mailAddress);

    return tryCount;
  }

  /**
   * ログイン試行回数を更新
   *
   * @param tryCount    試行回数
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return 処理の結果
   */
  public boolean loginTryUpdate(int tryCount, String mailAddress) {
    int rows = userRepository.loginTryUpdate(tryCount, mailAddress);

    if (rows == 1) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * ログイン試行回数をリセット
   *
   * @param mailAddress ログイン時入力されたメールアドレス
   *
   * @return 処理の結果
   */
  public boolean isLoginTryReset(String mailAddress) {
    int rows = userRepository.loginTryReset(mailAddress);

    if (rows == 1) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * （ログインするときだけに使用）
   * 管理者であるかチェック
   *
   * @param mailAddress メールアドレス
   *
   * @return 管理者ならtrue、それ以外はfalse
   */
  public boolean isAdminOnLogin(String mailAddress) {
    String role = userRepository.isAdminOnLogin(mailAddress);

    if (role.equals("ADMIN")) {
      return true;
    } else {
      return false;
    }

  }

  /**
   * ユーザーの重複チェック
   * メールアドレスがDBに存在する場合、登録済ユーザーと判断します。
   *
   * @param mailAddress メールアドレス
   *
   * @return 重複があればtrue、なければfalse
   */
  public boolean check(String mailAddress) {
    int rows = userRepository.userDupticalCheck(mailAddress);

    if (rows == 1) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * 指定のユーザーのログイン状態を保持
   *
   * @param userId ユーザーID
   *
   * @return 成功可否
   */
  public boolean loginStore(String userId) {
    int rows = userRepository.loginStore(userId);

    if (rows == 1) {
      return true;
    } else {
      return false;
    }
  }

  /** ユーザーIDのプレフィックス */
  private static final String PREFIX_USER_ID = "U";
  /** ユーザーIDの開始番号 */
  private static final String START_NO = "0001";

  /**
   * 新しいユーザーIDの生成.
   *
   * @return 生成されたユーザーID
   */
  String createUserId() {
    // 最大のユーザーIDを取得する（新規登録画面②のSQL）
    String maxUserId = userRepository.selectMaxUserId();
    if (maxUserId != null) {
      // 最大のユーザーIDに1を加える
      return PREFIX_USER_ID + String.format("%04d", Integer.parseInt(maxUserId.substring(1)) + 1);
    } else {
      // ユーザーIDが1件も存在しない場合、開始番号を返す
      return PREFIX_USER_ID + START_NO;
    }
  }

  /**
   * 指定されたユーザーIDに基づいたユーザー名取得.
   *
   * @param userId
   * @return ユーザー名
   */
  public String getUserName(String userId) {
    return userRepository.selectUserName(userId);
  }

  /**
   * パスワードの妥当性を検証する.
   * パスワードは8文字以上で、少なくとも1つの小文字、1つの大文字、1つの数字を含む必要があります。
   *
   * @param password 検証するパスワード
   * @return 妥当なパスワードであればtrue、そうでなければfalse
   */
  public boolean isPasswordValid(String password) {
    if (password.length() < 8) {
      return false;
    }
    Pattern p = Pattern.compile("\\p{Lower}+");
    Matcher m = p.matcher(password);
    if (!m.find()) {
      return false;
    }

    Pattern p2 = Pattern.compile("\\p{Upper}+");
    Matcher m2 = p2.matcher(password);
    if (!(m2.find())) {
      return false;
    }

    Pattern p3 = Pattern.compile("\\d+");
    Matcher m3 = p3.matcher(password);
    if (!(m3.find())) {
      return false;
    }

    return true;
  }

  /**
   * アカウントロック
   * ログインに連続５回失敗した場合、または３週間ログインがない場合はアカウントを停止（有効性を N に変更）
   *
   * @param mailAddress メールアドレス
   */
  public boolean accountLock(String mailAddress) {
    userRepository.accountLock(mailAddress);
    return true;
  }

  /**
   * 最終ログインから３週間経過しているか検証
   *
   * @param mailAddress メールアドレス
   *
   * @return 検証結果
   */
  public boolean isLoginWeekCheck(String mailAddress) {
    boolean result = userRepository.isLoginWeekCheck(mailAddress);

    return result;
  }

  /**
   * ロックされたアカウントでログインしようとしていないか検証
   * LOCKEDになっている、つまり当アカウントがロックされていた場合に、表示するメッセージを制御します。
   *
   * @param mailAddress メールアドレス
   *
   * @return 入力されたメールアドレスの行の、LOCKEDが Y ならtrue、そうでなければfalse
   */
  public boolean isLocked(String mailAddress) {
    boolean result = userRepository.isLocked(mailAddress);

    return result;
  }

  /**
   * 最終ログイン日を更新
   *
   * @param userId ユーザーＩＤ
   *
   * @return 成功可否
   */
  public boolean loginedAtUpdate(String userId) {
    int rows = userRepository.loginedAtUpdate(userId);

    if (!(rows == AppConstants.EXPECTED_UPDATE_COUNT)) {
      return false;
    } else {
      return true;
    }
  }

  /**
   * （管理者専用）管理者以外で登録されているユーザー一覧を取得
   *
   * @return 管理者以外で登録されているユーザー一覧（リスト形式）
   */
  public List<AdminUserData> getNotAdminUsers() {
    List<AdminUserData> users = userRepository.getNotAdminUsers();

    return users;
  }

  /**
   * （管理者専用）指定したユーザーを強制退会
   *
   * @param userIds ユーザーＩＤ（複数ある場合はカンマ区切り）
   *
   * @return 成功可否
   */
  public boolean adminUserDelete(List<String> userIds) {
    for (String userId : userIds) {
      int rows = userRepository.adminUserDelete(userId);

      if (!(rows == AppConstants.EXPECTED_UPDATE_COUNT)) {
        return false;
      }
    }

    return true;
  }

  /**
   * （管理者専用）現在アカウントロックがかかっているユーザーを取得
   *
   * @return 現在アカウントロックがかかっているユーザー一覧（リスト形式）
   */
  public List<AdminUserData> getNowLockedUsers() {
    List<AdminUserData> nowLockedUsers = userRepository.getNowLockedUsers();

    return nowLockedUsers;
  }

  /**
   * （管理者専用）アカウントロック解除
   *
   * @param userIds ユーザーＩＤ（複数ある場合はカンマ区切り）
   *
   * @return 成功可否
   */
  public boolean accountUnlock(String userIds) {
    String[] ids = userIds.split(",");

    // 複数ある可能性もあるので、拡張for文で処理
    for (String id : ids) {
      int rows = userRepository.accountUnlock(id);

      if (!(rows == AppConstants.EXPECTED_UPDATE_COUNT)) {
        return false;
      }

      String mailAddress = userRepository.selectMailAddress(id);
      // ログイン試行回数をリセット
      this.isLoginTryReset(mailAddress);
    }

    return true;
  }

  /**
   * パスワードの妥当性を検証する.
   *
   * @param userId          ユーザーＩＤ
   * @param currentPassword 現在のパスワード
   * @param newPassword     新しいパスワード
   * @return パスワード変更が成功した場合はtrue、失敗した場合はfalse
   */
  public boolean changePassword(String userId, String currentPassword, String newPassword) {
    // 現在のパスワードが正しいか確認
    String storedPasswordHash = userRepository.getUserPasswordHash(userId);
    if (!passwordEncoder.matches(currentPassword, storedPasswordHash)) {
      return false;
    }
    if (!isPasswordValid(newPassword)) {
      return false;
    }

    int rows = userRepository.updatePassword(userId, newPassword);

    if (!(rows == AppConstants.EXPECTED_UPDATE_COUNT)) {
      return false;
    } else {
      return true;
    }
  }

  /**
   * 指定されたメールアドレスに基づいて、ユーザーが有効な状態であるか検証する.
   *
   * @param mailAddress メールアドレス
   *
   * @return 有効な状態であればtrue、無効な状態であればfalse
   */
  public boolean isEnabledByMailAddress(String mailAddress) {
    return userRepository.isEnabledByMailAddress(mailAddress);
  }
}
