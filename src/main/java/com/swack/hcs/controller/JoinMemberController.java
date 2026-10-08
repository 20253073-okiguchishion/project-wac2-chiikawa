package com.swack.hcs.controller;

import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.RoomService;
import com.swack.hcs.util.Loggable;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * メンバー追加コントローラ.
 */
@Controller
public class JoinMemberController implements Loggable {

  private final RoomService roomService;
  private final LoginService loginService;

  JoinMemberController(RoomService roomService, LoginService loginService) {
    this.roomService = roomService;
    this.loginService = loginService;
  }

  /**
   * 部屋参加画面表示.
   *
   * @param roomId 部屋ＩＤ
   * @param model  モデル
   * @return 部屋参加画面
   */
  @GetMapping("/joinmember")
  public String get(@RequestParam("roomId") String roomId, Model model) {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }
    String userId = loginService.getLoginedUserId();
    if (!roomService.isRoomJoined(roomId, userId)) {
      // 自分が参加していないルームへのアクセスは拒否
      return "redirect:/?roomId=R0000";
    }
    model.addAttribute("roomId", roomId);
    List<UserData> joinableUsers = roomService.getJoinableUsers(roomId);
    model.addAttribute("joinableUsers", joinableUsers);
    return "joinmember";
  }

  /**
   * 部屋参加処理.
   *
   * @param roomId  部屋ＩＤ
   * @param userIds 招待するユーザのＩＤ（複数ある場合はカンマ区切り）
   * @param model   モデル
   * @return 部屋参加後のリダイレクト先
   */
  @PostMapping("/joinmember")
  public String post(@RequestParam("roomId") String roomId,
      @RequestParam(name = "userIds", required = false) List<String> userIds,
      Model model) {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }
    String userId = loginService.getLoginedUserId();
    if (!roomService.isRoomJoined(roomId, userId)) {
      return "redirect:/?roomId=R0000";
    }
    if (userIds == null || userIds.isEmpty()) {
      model.addAttribute("errorMessage", "ユーザーが選択されていません。");
      model.addAttribute("roomId", roomId);
      model.addAttribute("joinableUsers", roomService.getJoinableUsers(roomId));
      return "joinmember";
    }
    roomService.inviteUsers(roomId, userIds);
    return "redirect:/?roomId=" + roomId;
  }
}
