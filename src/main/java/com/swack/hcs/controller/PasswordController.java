package com.swack.hcs.controller;

import com.swack.hcs.service.LoginService;

import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.swack.hcs.service.UserService;
import com.swack.hcs.util.Loggable;



/**
 * パスワード変更コントローラ.
 */
@Controller
public class PasswordController implements Loggable {

  private static final Pattern PASSWORD_PATTERN =
      Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$");

  private final LoginService loginService;
  @Autowired
  private UserService userService;

  PasswordController(LoginService loginService) {
    this.loginService = loginService;
  }

  /**
   * パスワード変更画面表示
   *
   * @return パスワード変更画面
   */
  @GetMapping("/changepassword")
  public String get() {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }
    return "changepassword";
  }

  /**
   * パスワード変更
   *
   * @param currentPassword 現在のパスワード
   * @param newPassword     新しいパスワード
   * @param confirmPassword 確認用パスワード
   * @param model モデル
   *
   * @return 変更に成功した場合はログイン画面、それ以外はパスワード変更画面
   */
  @PostMapping("/changepassword")
  public String post(
      @RequestParam(name = "currentpassword") String currentPassword,
      @RequestParam(name = "newpassword") String newPassword,
      @RequestParam(name = "confirmpassword") String confirmPassword,
      Model model) {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }

    // パスワードのバリデーション
    if (newPassword == null || !PASSWORD_PATTERN.matcher(newPassword).matches()) {
      model.addAttribute("errorMessage", "パスワードは英数字を含む8文字以上で入力してください。");
      return "changepassword";
    }

    // パスワード確認
    if (!newPassword.equals(confirmPassword)) {
      model.addAttribute("errorMessage", "新しいパスワードと確認用パスワードが一致しません。");
      return "changepassword";
    }

    String userId = loginService.getLoginedUserId();
    boolean updated = userService.changePassword(userId, currentPassword, newPassword);

    if (!updated) {
      model.addAttribute("errorMessage", "パスワードの変更に失敗しました。");
      return "changepassword";
    }

    loginService.logout();
    return "redirect:/login?passwordChanged=true";
  }
}
