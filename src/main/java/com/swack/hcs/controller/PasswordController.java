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
      @RequestParam(name = "currentpassword") String currentpassword,
      @RequestParam(name = "newpassword") String newpassword,
      @RequestParam(name = "confirmpassword") String confirmpassword,
      HttpSession session,
      Model model) {

    // ログイン中のユーザー情報を取得する前提
    UserData loginUser = (UserData) session.getAttribute("loginUser");
    if (loginUser == null) {
      model.addAttribute("errorMessage", "ログインしていません。");
      return "changepassword";
    }

    if (!newpassword.equals(confirmpassword)) {
      model.addAttribute("errorMessage", "新しいパスワードが一致しません。");
      return "changepassword";
    }

    // 現在のパスワードが正しいか確認
    if (!userService.isPasswordValid(currentpassword)) {
      model.addAttribute("errorMessage", "現在のパスワードが違います。");
      return "changepassword";
    }

    // パスワード変更
    userService.changePassword(loginService.getLoginedUserId(), currentpassword, newpassword);

    model.addAttribute("Message", "パスワードを変更しました。");
    return "changepassword";
  }
}
