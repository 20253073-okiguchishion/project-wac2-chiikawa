package com.swack.hcs.controller;

import com.swack.hcs.bean.Room;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.RoomService;
import com.swack.hcs.util.Loggable;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * 部屋参加コントローラ.
 */
@Controller
public class JoinRoomController implements Loggable {

  @Autowired
  private RoomService roomService;

  @Autowired
  private LoginService loginService;

  /**
   * 部屋参加画面表示.
   *
   * @param model モデル
   * @return 部屋参加画面
   */
  @GetMapping("/joinroom")
  public String get(Model model) {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }
    String userId = loginService.getLoginedUserId();
    List<Room> publicRooms = roomService.getPublicRooms(userId);
    model.addAttribute("publicRooms", publicRooms);

    return "joinroom";
  }

  /**
   * 部屋参加処理.
   *
   * @param roomId 参加するルームID
   * @param model  モデル
   * @return 遷移先
   */
  @PostMapping("/joinroom")
  public String post(@RequestParam(name = "roomId", required = false) List<String> roomIds, Model model) {
    if (!loginService.isLogin()) {
      return "redirect:/login";
    }
    String userId = loginService.getLoginedUserId();
    if (roomIds == null || roomIds.isEmpty()) {
      model.addAttribute("errorMessage", "参加するルームが選択されていません。");
      model.addAttribute("publicRooms", roomService.getPublicRooms(userId));
      return "joinroom";
    }
    for (String roomId : roomIds) {
      boolean joined = roomService.joinPublicRoom(roomId, userId);
      if (!joined) {
        model.addAttribute("errorMessage", "参加できないルームが含まれていました。");
        model.addAttribute("publicRooms", roomService.getPublicRooms(userId));
        return "joinroom";
      }
    }
    return "redirect:/?roomId=" + roomIds.get(0);
  }
}
