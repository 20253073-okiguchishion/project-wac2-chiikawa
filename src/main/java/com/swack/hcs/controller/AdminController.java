package com.swack.hcs.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.UserService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * 管理者用コントローラ
 * 登録済のすべてのユーザーに対して、管理者のみが実行できる機能を提供します。
 */
@Controller
public class AdminController {

  @Autowired
  private LoginService loginService;

  @Autowired
  private UserService userService;

  /**
   * 管理者用画面表示
   */
  @GetMapping("/admin")
  public String get() {
    // 管理者ログインチェック
    boolean check = isAdmin();

    // 管理者ではない場合はアクセス拒否
    if (!(check)) {
      return "redirect:/?roomId=R0000";
    }

    return "admin";
  }

  /**
   * 指定したユーザーを強制退会
   *
   * @param userIds ユーザーＩＤ（複数ある場合はカンマ区切り）
   * @param model   モデル
   *
   * @return 管理者用画面
   */
  @PostMapping("admin_user_del")
  public String admin_user_delete(@RequestParam (name = "userIds") String userIds, Model model) {
    boolean result = userService.admin_user_delete(userIds);

    if (!result) {
      model.addAttribute("errorMsg", "delete failed");
    } else {
      model.addAttribute("message", "deleted");
    }

    return "admin";
  }

  /**
   * 管理者かどうかを判定する.
   * @return 管理者の場合はtrue、それ以外はfalse
   */
  private boolean isAdmin() {
    UserData userData = loginService.getLoginedUserInfo();
    if (userData == null) {
      return false;
    }
    return userData.isAdmin();
  }
}
