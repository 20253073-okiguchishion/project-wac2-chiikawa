package com.swack.hcs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.RoomService;
import com.swack.hcs.util.AppConstants;
import com.swack.hcs.util.Loggable;


/**
 * 部屋作成コントローラ.
 * 部屋の作成画面の表示と、部屋作成処理を担当します。
 */
@Controller
public class CreateRoomController implements Loggable {

  @Autowired
  private RoomService roomService;

  @Autowired
  private LoginService loginService;

  /**
   * 部屋作成画面表示.
   *
   * @return 部屋作成画面
   */
  @GetMapping("/createroom")
  public String get(Model model) {
    if (!loginService.isLogin()) {
      // ユーザーがログインしていない場合、ログイン画面にリダイレクト
      return "redirect:/login";
    }
    setCreateRoomModel(model);
    return "createroom";
  }

  /**
   * 部屋作成処理.
   *
   * @param roomName 部屋名
   * @param privated 非公開フラグ
   * @param model   モデル
   * @return 部屋作成後のリダイレクト先
   */
  @PostMapping("/createroom")
  public String post(@RequestParam("roomName") String roomName,
      @RequestParam(name = "privated", required = false, defaultValue = "false") boolean privated,
      @RequestParam(name = "inviteUserIds", required = false) List<String> inviteUserIds, Model model) {
    if (!loginService.isLogin()) {
      // ユーザーがログインしていない場合、ログイン画面にリダイレクト
      return "redirect:/login";
    }
    if (roomName == null || roomName.trim().isEmpty() || roomName.length() > 50) {
      // ルーム名が空または50文字を超える場合、エラーメッセージを設定して部屋作成画面に戻る
      model.addAttribute("errorMessage", AppConstants.MSG_ERR_USERS_PARAM_MISTAKE);
      setCreateRoomModel(model);
      return "createroom";
    }
    if (privated && !isAdmin()) {
      // 非公開ルームは管理者のみ作成可能
      model.addAttribute("errorMessage", AppConstants.MSG_ERR_ROOM_PRIVATED_ONLY_ADMIN);
      setCreateRoomModel(model);
      return "redirect:/?roomId=R0000";
    }
    if (roomService.isRoomNameExists(roomName)) {
      // ルーム名が既に存在する場合、エラーメッセージを設定して部屋作成画面に戻る
      model.addAttribute("errorMessage", AppConstants.MSG_ERR_ROOM_ISREGISTERED);
      setCreateRoomModel(model);
      return "createroom";
    }
    String userId = loginService.getLoginedUserId();
    Room room = roomService.createRoom(roomName, privated, userId);
    if (inviteUserIds != null && !inviteUserIds.isEmpty()) {
      roomService.inviteUsers(room.roomId(), inviteUserIds);
    }
    return "redirect:/?roomId=" + room.roomId();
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

  /**
   * 部屋作成画面のモデルを設定する.
   *
   * @param model モデル
   */
  private void setCreateRoomModel(Model model) {
    String userId = loginService.getLoginedUserId();
    model.addAttribute("users", roomService.getUsers(userId));
    model.addAttribute("isAdmin", isAdmin());
  }

}
