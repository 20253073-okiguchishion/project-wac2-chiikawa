package com.swack.hcs.controller;

import com.swack.hcs.repository.ChatRepository;
import com.swack.hcs.repository.UserRepository;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.UserService;
import com.swack.hcs.util.AppConstants;
import com.swack.hcs.util.Loggable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * ログインコントローラ.
 */
@Controller
public class LoginController implements Loggable {

  private final UserRepository userRepository;

  private final ChatRepository chatRepository;

  @Autowired
  private UserService userService;

  @Autowired
  private LoginService loginService;

  LoginController(ChatRepository chatRepository, UserRepository userRepository) {
    this.chatRepository = chatRepository;
    this.userRepository = userRepository;
  }

  /**
   * ログイン画面表示.
   *
   * @return 前回ログインしたユーザーの、ログイン状態保持になっていればチャット画面、されていなければログイン画面
   */
  @GetMapping("/login")
  public String get(
      @RequestParam(name = "passwordchanged", required = false, defaultValue = "false") boolean passwordChanged,
      Model model) {
    if (loginService.isLogin() && userService.loginStore(loginService.getLoginedUserId())) {
      return "redirect:/?roomId=R0000";
    }

    if (passwordChanged) {
      model.addAttribute("successMessage", "パスワードが正常に変更されました。");
    }

    return "login";
  }

  /**
   * ログイン.
   *
   * @param mailAddress  メールアドレス
   * @param password     パスワード
   * @param isLoginStore 「ログイン状態保持」のチェックが入っていた場合はloginStore、そうでなければnull
   * @param model        モデル
   * @return チャット画面
   */
  @PostMapping("/login")
  public String login(@RequestParam(name = "mailAddress") String mailAddress,
      @RequestParam(name = "password") String password,
      @RequestParam(name = "isLoginStore", required = false) String isLoginStore, Model model) {
    log().info("[login:post]mailAddress:" + mailAddress);

    // ログイン処理
    boolean result = loginService.login(mailAddress, password);
    if (!result) {
      // ログイン失敗時に、試行回数がカウントアップ
      // カウントが５に到達（＝連続５回失敗）したらアカウントをロック
      // まず、入力されたメールアドレスを基に、DBから当該ユーザーのログイン試行回数を取り出す
      int loginCount = userService.loginTrySelect(mailAddress);

      // 管理者はロックの対象外なので、管理者であるかをチェック
      boolean adminCheck = userService.isAdminOnLogin(mailAddress);

      // DBとメールアドレスが一致するものがなく、１行も出なかった場合、または管理者である場合
      if (loginCount == 99 || adminCheck == true) {
        model.addAttribute("errorMsg", AppConstants.MSG_ERR_LOGIN_PARAM_MISTAKE);
        return "login";
      } else {
        // ロックされた、または無効なアカウントでログインしようとしていないか検証
        boolean disabled = userService.isLocked(mailAddress);
        if (disabled) {
          model.addAttribute("errorMsg", "disabled:" + mailAddress);
          return "login";
        }

        // 試行回数がカウントアップ
        loginCount++;

        if (loginCount >= 5) {
          userService.accountLock(mailAddress);
          model.addAttribute("errorMsg", "locked:" + mailAddress);
        } else {
          model.addAttribute("errorMsg", AppConstants.MSG_ERR_LOGIN_PARAM_MISTAKE);
        }

        // 当該ユーザーの試行回数を保存
        userService.loginTryUpdate(loginCount, mailAddress);
        return "login";

      }

    } else {
      // メールアドレスもパスワードも一致した場合でも、ロックされた、または無効なアカウントでログインしようとしていないか検証
      boolean disabled = userService.isLocked(mailAddress);
      if (disabled) {
        model.addAttribute("errorMsg", "disabled:" + mailAddress);
        return "login";
      }
    }

    // 最終ログインから３週間経過しているか？
    boolean weeksCheck = userService.loginWeekCheck(mailAddress);

    if (weeksCheck) {
      // ３週間経過していた場合はアカウントをロック
      userService.accountLock(mailAddress);
      model.addAttribute("errorMsg", "locked:" + mailAddress);
      return "login";
    }

    // ここまで来たら、最終ログイン日を更新
    if (!(userService.logined_at_update(loginService.getLoginedUserId()))) {
      model.addAttribute("errorMsg", AppConstants.MSG_ERR_DB_PROCESS);
      return "login";
    }

    // ログイン試行回数をリセット
    userService.loginTryReset(mailAddress);

    // 「ログイン状態保持」のチェックが入っているか？
    if (isLoginStore != null) {
      userService.loginStore(loginService.getLoginedUserId());
    }

    return "redirect:/?roomId=R0000";
  }

  /**
   * ログアウト.
   *
   * @return ログイン画面
   */
  @GetMapping("/logout")
  public String logout() {

    String userId = loginService.getLoginedUserId();
    log().info("[logout:get]userId:" + userId);

    // ログインユーザ情報を破棄
    loginService.logout();

    return "redirect:/login";
  }
}
