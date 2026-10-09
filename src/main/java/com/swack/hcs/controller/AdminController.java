package com.swack.hcs.controller;

import com.swack.hcs.service.RoomService;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.swack.hcs.bean.AdminUserData;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.UserService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 管理者用コントローラ
 * 登録済のすべてのユーザーに対して、管理者のみが実行できる機能を提供します。
 */
@Controller
public class AdminController {

  private final RoomService roomService;

  @Autowired
  private LoginService loginService;

  @Autowired
  private UserService userService;

  AdminController(RoomService roomService) {
    this.roomService = roomService;
  }

  /**
   * 管理者用画面表示.
   * 強制退会用の対象ユーザー一覧と、アカウントロック解除用のロック中ユーザー一覧を併せて表示する.
   *
   * @param model モデル
   * @return 管理者用画面（管理者でない場合はトップ画面へリダイレクト）
   */
  @GetMapping("/admin")
  public String get(Model model) {
    // 管理者ではない場合はアクセス拒否
    if (!isAdmin()) {
      return "redirect:/?roomId=R0000";
    }

    List<AdminUserData> nowLockedUsers = userService.getNowLockedUsers();
    List<AdminUserData> users = userService.getNotAdminUsers();

    if (users.isEmpty()) {
      model.addAttribute("noAdminUsersMsg", "管理者でないユーザーが存在しません。");
    } else {
      model.addAttribute("users", users);
    }

    if (nowLockedUsers.isEmpty()) {
      model.addAttribute("noLockedUsersMsg", "ロック中のユーザーが存在しません。");
    } else {
      model.addAttribute("nowLockedUsers", nowLockedUsers);
    }

    return "admin";
  }

  /**
   * 指定したユーザーを強制退会
   *
   * @param userIds            ユーザーＩＤのリスト
   * @param redirectAttributes リダイレクト属性
   *
   * @return 管理者画面へリダイレクト
   */
  @PostMapping(value = "/admin", params = "action=delete")
  public String adminUserDelete(@RequestParam(name = "userIds", required = false) List<String> userIds,
      RedirectAttributes redirectAttributes) {
    UserData userData = loginService.getLoginedUserInfo();
    if (userData == null || !userData.isAdmin()) {
      return "redirect:/?roomId=R0000";
    }
    if (userIds == null || userIds.isEmpty()) {
      redirectAttributes.addFlashAttribute("errorMessage", "ユーザーが選択されていません。");
      return "redirect:/admin";
    }

    boolean result = userService.adminUserDelete(userIds);

    if (!result) {
      redirectAttributes.addFlashAttribute("errorMessage", "退会処理に失敗しました。");
    } else {
      roomService.deleteJoinRoom(userIds);
      redirectAttributes.addFlashAttribute("message", "退会処理が完了しました。");
    }

    return "redirect:/admin";
  }

  /**
   * アカウントロック解除.
   *
   * @param userIds            ユーザーＩＤ（複数ある場合はカンマ区切り）
   * @param redirectAttributes リダイレクト属性
   * @return 管理者画面へリダイレクト（管理者でない場合はトップ画面へリダイレクト）
   */
  @PostMapping(value = "/admin", params = "action=unlock")
  public String accountUnlock(@RequestParam(name = "unlockUserIds") String userIds,
      RedirectAttributes redirectAttributes) {
    if (!isAdmin()) {
      return "redirect:/?roomId=R0000";
    }

    boolean result = userService.accountUnlock(userIds);

    if (!result) {
      redirectAttributes.addFlashAttribute("errorMessage", "ユーザーのロックを解除できませんでした。");
    } else {
      redirectAttributes.addFlashAttribute("message", "正常にロックが解除されました。");
    }

    return "redirect:/admin";
  }

  /**
   * 管理者かどうかを判定する.
   *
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
