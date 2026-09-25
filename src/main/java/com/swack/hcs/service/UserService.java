package com.swack.hcs.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
   *
   * @param userName 氏名
   * @param mailAddress メールアドレス
   * @param password パスワード
   *
   * @return 登録に成功した場合はtrue、失敗した場合はfalse
   */
  public boolean insert(String userName, String mailAddress, String password) {
    String userId = createUserId();
    int updateRow = userRepository.save(userId, userName, mailAddress, password);

    if (updateRow != AppConstants.EXPECTED_UPDATE_COUNT) {
      return false;
    }

    return true;
  }

  /**
   * ユーザーの重複チェック
   *
   * @param userName 氏名
   * @param mailAddress メールアドレス
   *
   * @return 重複があればtrue、なければfalse
   */
  public boolean check(String userName, String mailAddress) {
    int rows = userRepository.userDupticalCheck(userName, mailAddress);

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
   * @param userId
   * @return ユーザー名
   */
  public String getUserName(String userId) {
    return userRepository.selectUserName(userId);
  }

  /**
   * パスワードの妥当性チェック.
   *
   * @param password パスワード
   * @return 妥当な場合はtrue、そうでなければfalse
   */
  public boolean isPasswordValid(String password) {
    if (password.length() < 8) {
      return false;
    }
    // パスワードは、大文字小文字数字が併用されているか？
    // 小文字の有無チェック
    // 小文字が1文字以上というパターンを生成
    Pattern p = Pattern.compile("\\p{Lower}+");

    // 入力されたパスワードと照合
    Matcher m = p.matcher(password);
    if (!m.find()) {
      return false;
    }

    // 大文字の有無チェック
    // 大文字が1文字以上というパターンを生成
    Pattern p2 = Pattern.compile("\\p{Upper}+");

    // 入力されたパスワードと照合
    Matcher m2 = p2.matcher(password);
    if (!(m2.find())) {
      return false;
    }

    // 数字の有無チェック
    // 数字が1文字以上というパターンを生成
    Pattern p3 = Pattern.compile("\\d+");

    // 入力されたパスワードと照合
    Matcher m3 = p3.matcher(password);
    if (!(m3.find())) {
      return false;
    }

    return true;
  }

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

    if (rows == 1) {
      return true;
    } else {
      return false;
    }
  }
}
