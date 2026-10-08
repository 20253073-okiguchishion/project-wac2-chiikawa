package com.swack.hcs.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.swack.hcs.bean.UserData;
import com.swack.hcs.repository.UserRepository;
import com.swack.hcs.util.AppConstants;

/**
 * ログイン管理の業務ロジッククラス.
 * ログイン関連の操作を提供します。
 *
 * @author 情報太郎
 */
@Transactional
@Service
public class LoginService {

  /** セッションに格納するユーザーデータのキー */
  private final String SESSION_USER_DATA_KEY = "userData";

  /** セッション情報 */
  @Autowired
  HttpSession session;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private UserService userService;

  /**
   * ログイン処理.
   *
   * @param mailAddress メールアドレス
   * @param password    パスワード
   * @return ログイン成功時はtrue、失敗時はfalse
   */
  public boolean login(String mailAddress, String password) {

    UserData userData = userRepository.login(mailAddress, password);
    if (userData == null) {
      // ユーザーデータが取得できなかった場合はログイン失敗
      return false;
    }

    // ログイン成功時はセッションにユーザーデータを格納
    setLoginedUserInfo(userData);

    return true;
  }

  /**
   * ログイン試行処理.
   *
   * @param mailAddress  メールアドレス
   * @param password     パスワード
   * @param isLoginStore 「ログイン状態保持」のチェックが入っていた場合はloginStore、そうでなければnull
   * @return ログイン結果のステータスを表す文字列
   */
  public String attemptLogin(String mailAddress, String password, String isLoginStore) {
    boolean result = login(mailAddress, password);
    if (!result) {
      int loginCount = userService.loginTrySelect(mailAddress);
      boolean adminCheck = userService.isAdminOnLogin(mailAddress);
      if (loginCount == AppConstants.LOGIN_TRY_NOT_FOUND || adminCheck) {
        return "MISMATCH";
      }

      boolean isEnabled = userService.isEnabledByMailAddress(mailAddress);
      if (!isEnabled) {
        return "WITHDRAWN";
      }

      boolean isLocked = userService.isLocked(mailAddress);
      if (isLocked) {
        return "LOCKED";
      }

      loginCount++;

      if (loginCount >= AppConstants.MAX_LOGIN_ATTEMPTS) {
        userService.accountLock(mailAddress);
      }

      userService.loginTryUpdate(loginCount, mailAddress);

      if (loginCount >= AppConstants.MAX_LOGIN_ATTEMPTS) {
        return "LOCKED";
      } else {
        return "MISMATCH";
      }

    }
    boolean isPasswordCorrectLocked = userService.isLocked(mailAddress);
    if (isPasswordCorrectLocked) {
      return "LOCKED";
    }
    boolean isLoginWeek = userService.isLoginWeekCheck(mailAddress);
    if (isLoginWeek) {
      return "LOCKED";
    }
    String loginedUserId = this.getLoginedUserId();
    if (!(userService.loginedAtUpdate(loginedUserId))) {
      return "DBERROR";
    }
    userService.isLoginTryReset(mailAddress);

    if (isLoginStore != null) {
      userService.loginStore(loginedUserId);
    }
    return "SUCCESS";
  }

  /**
   * ログアウト処理.
   */
  public void logout() {
    // セッション情報を破棄
    session.invalidate();
  }

  /**
   * ログイン中ユーザーのユーザーIDを取得.
   *
   * @return ログイン中ユーザーのユーザーID
   */
  public String getLoginedUserId() {
    UserData userData = (UserData) session.getAttribute(SESSION_USER_DATA_KEY);

    if (userData == null) {
      return "Unknown User(セッション格納無し)";
    }

    return userData== null ? null : userData.userId();
  }

  /**
   * ログイン中ユーザーのユーザーデータを取得.
   *
   * @return ログイン中ユーザーのユーザーデータ(未ログインの場合はnull)
   */
  public UserData getLoginedUserInfo() {
    UserData userData = (UserData) session.getAttribute(SESSION_USER_DATA_KEY);
    return userData;
  }

  /**
   * ログイン中ユーザーのユーザーデータを設定.
   *
   * @param userData ユーザーデータ
   */
  public void setLoginedUserInfo(UserData userData) {
    // ログイン成功時はセッションにユーザーデータを格納
    session.setAttribute(SESSION_USER_DATA_KEY, userData);
  }

  /**
   * ログインチェック.
   *
   * @return ログイン中の場合はtrue、未ログインの場合はfalse
   */
  public boolean isLogin() {
    // ログインチェック
    UserData userData = (UserData) session.getAttribute(SESSION_USER_DATA_KEY);
    if (userData == null) {
      return false;
    }

    return true;
  }

  /**
   * 指定されたユーザーが有効な状態であるか検証する.
   *
   * @return 有効な状態であればtrue、無効な状態であればfalse
   */
  public boolean isUserEnabled() {
    UserData userData = getLoginedUserInfo();
    if (userData == null) {
      return false;
    }
    boolean isEnabled = userRepository.isUserEnabled(userData.userId());
    return isEnabled;
  }
}
