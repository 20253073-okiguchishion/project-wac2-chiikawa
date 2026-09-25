package com.swack.hcs.controller;

import com.swack.hcs.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.UserService;
import com.swack.hcs.util.Loggable;

import jakarta.servlet.http.HttpSession;

@Controller
public class PasswordController implements Loggable {

  private final LoginService loginService;
  @Autowired
  private UserService userService;

  PasswordController(LoginService loginService) {
    this.loginService = loginService;
  }

  @GetMapping("/changepassword")
  public String get() {
    return "changepassword";
  }

  @PostMapping("/changepassword")
  public String post(
      @RequestParam(name = "currentpassword") String currentPassword,
      @RequestParam(name = "newpassword") String newPassword,
      @RequestParam(name = "confirmpassword") String confirmPassword,
      HttpSession session,
      Model model) {

    // パスワード確認
    if (!newPassword.equals(confirmPassword)) {
      model.addAttribute("errorMessage", "新しいパスワードと確認用パスワードが一致しません。");
      return "changepassword";
    }

    String userId = loginService.getLoginedUserId();
    // パスワード変更
    boolean updated = userService.changePassword(userId, currentPassword, newPassword);

    if (!updated) {
      model.addAttribute("errorMessage", "パスワードの変更に失敗しました。");
      return "changepassword";
    }

    // パスワード変更成功後、セッションを無効化してログアウト
    session.invalidate();
    return "redirect:/login?passwordChanged=true";
  }
}
