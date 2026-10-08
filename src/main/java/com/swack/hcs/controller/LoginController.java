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
   * @return ログイン成功時はチャット画面、失敗時はログイン画面
   */
  @PostMapping("/login")
  public String login(@RequestParam(name = "mailAddress") String mailAddress,
      @RequestParam(name = "password") String password,
      @RequestParam(name = "isLoginStore", required = false) String isLoginStore, Model model) {
    log().info("[login:post]mailAddress:" + mailAddress);

    String status = loginService.attemptLogin(mailAddress, password, isLoginStore);

    switch (status) {
      case "SUCCESS":
        return "redirect:/?roomId=R0000";
      case "MISMATCH":
        model.addAttribute("errorMsg", AppConstants.MSG_ERR_LOGIN_PARAM_MISTAKE);
        return "login";
      case "LOCKED":
        model.addAttribute("errorMsg", "locked:" + mailAddress);
        return "login";
      case "DBERROR":
        model.addAttribute("errorMsg", AppConstants.MSG_ERR_DB_PROCESS);
        return "login";
      default:
        model.addAttribute("errorMsg", AppConstants.MSG_ERR_SYSTEM);
        return "login";
    }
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
