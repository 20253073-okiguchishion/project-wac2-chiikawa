package com.swack.hcs.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.swack.hcs.bean.ChatLog;
import com.swack.hcs.bean.ChatUnReaded;
import com.swack.hcs.bean.IsStared;
import com.swack.hcs.bean.LookOrReadedButton;
import com.swack.hcs.bean.MustLook;
import com.swack.hcs.bean.MustLookCount;
import com.swack.hcs.bean.Room;
import com.swack.hcs.bean.StaredChatLog;
import com.swack.hcs.bean.UserData;
import com.swack.hcs.service.ChatService;
import com.swack.hcs.service.LoginService;
import com.swack.hcs.service.RoomService;
import com.swack.hcs.util.AppConstants;
// import com.swack.hcs.service.ChatServiceDummy;
import com.swack.hcs.util.Loggable;

/**
 * メインコントローラ.
 */
@Controller
public class MainController implements Loggable {

  @Autowired
  private LoginService loginService;

  @Autowired
  private ChatService chatService;

  @Autowired
  private RoomService roomService;

  // Dummy
  // @Autowired
  // private ChatServiceDummy chatService;

  /**
   * メイン画面表示.
   *
   * @param roomId 部屋ID
   * @param model  モデル
   * @return メイン画面
   */
  @GetMapping("/")
  public String get(
      @RequestParam(name = "roomId", required = false) String roomId,
      Model model) {
    log().info("[/:get]roomid:" + roomId);

    UserData user = loginService.getLoginedUserInfo();

    if (roomId == null) {
      // 初期ルームをeveryoneにする
      roomId = "R0000";
    }

    // 新規ユーザーが初めてメイン画面にアクセスしたとき、どのルームにも入っていないので、初期ルームのeveryoneへ自動的に参加
    boolean unJoinedCheck = roomService.isAllRoomsUnJoined(user.userId());
    if (unJoinedCheck) {
      roomService.joinPublicRoom(roomId, user.userId());
    }

    // ルームにアクセスしたとき、アクセス先の各チャットに未読フラグがついていた場合、削除
    chatService.deleteUnReaded(roomId, user.userId());

    Room room = chatService.getRoom(roomId, user.userId());
    List<Room> roomList = chatService.getRoomList(user.userId());
    List<Room> directList = chatService.getDirectList(user.userId());
    List<ChatLog> chatLogList = chatService.getChatlogList(user.userId(), roomId);
    List<ChatUnReaded> chatUnReadedList = chatService.unReadedCount(user.userId());
    List<IsStared> isStaredList = chatService.staredCheck(roomId, user.userId());
    List<LookOrReadedButton> lookOrReadedButtonList = chatService.isMyChat(roomId, user.userId());
    List<MustLook> mustLookList = chatService.mustLookCheck(roomId, user.userId());
    List<MustLookCount> mustLookCountList = chatService.unLookedCount(user.userId());

    model.addAttribute("user", user);
    model.addAttribute("room", room);
    model.addAttribute("roomList", roomList);
    model.addAttribute("directList", directList);
    model.addAttribute("chatLogList", chatLogList);
    model.addAttribute("reactionMap", chatService.getReactionMap(roomId, user.userId()));
    model.addAttribute("chatUnReadedList", chatUnReadedList);
    model.addAttribute("isStaredList", isStaredList);
    model.addAttribute("lookOrReadedButtonList", lookOrReadedButtonList);
    model.addAttribute("mustLookList", mustLookList);
    model.addAttribute("mustLookCountList", mustLookCountList);
    return "main";
  }

  /**
   * チャット送信.
   *
   * @param roomId  部屋ID
   * @param message メッセージ
   * @return メイン画面
   */
  @PostMapping(value = "/main", params = "action=send")
  public String save(
      @RequestParam(name = "roomId") String roomId,
      @RequestParam(name = "message") String message, RedirectAttributes redirectAttributes) {
    log().info("[/:post]roomid:" + roomId + " message:" + message);

    if (!chatService.isMessageValid(message)) {
      redirectAttributes.addFlashAttribute("errorMessage", "メッセージは" + AppConstants.MAX_MESSAGE_LENGTH + "文字以内で入力してください。");
      return "redirect:/?roomId=" + roomId;
    }

    chatService.saveChatLog(roomId, loginService.getLoginedUserId(), message);

    return "redirect:/?roomId=" + roomId;
  }

  /**
   * メッセージにスターを付ける
   *
   * @param roomId    部屋ID
   * @param chatLogId チャットログID
   *
   * @return メイン画面
   */
  @PostMapping(value = "/main", params = "action=star")
  public String star(
      @RequestParam(name = "roomId") String roomId,
      @RequestParam(name = "chatLogId") int chatLogId) {

    chatService.star(loginService.getLoginedUserId(), chatLogId);

    return "redirect:/?roomId=" + roomId;
  }

  /**
   * ユーザーごとの、スターの付いたメッセージを一覧表示
   *
   * @param model モデル
   */
  @GetMapping("/staredShow")
  public String staredShow(Model model) {

    List<StaredChatLog> staredChatLogList = chatService.getStaredChatLogList(loginService.getLoginedUserId());
    UserData user = loginService.getLoginedUserInfo();
    List<Room> roomList = chatService.getRoomList(user.userId());
    List<Room> directList = chatService.getDirectList(user.userId());

    if (staredChatLogList.size() == 0) {
      model.addAttribute("errorMessage", "スター付きメッセージがありません。");
    } else {
      model.addAttribute("staredChatLogList", staredChatLogList);
    }
    model.addAttribute("user", user);
    model.addAttribute("roomList", roomList);
    model.addAttribute("directList", directList);

    return "staredList";
  }

  /**
   * メッセージに付けていたスターを削除
   *
   * @param roomId    部屋ID
   * @param chatLogId チャットログID
   * @param model     モデル
   *
   * @return メイン画面
   */
  @PostMapping(value = "/main", params = "action=starDelete")
  public String starDel(@RequestParam(name = "chatLogId") String chatLogId,
      @RequestParam(name = "roomId") String roomId, Model model) {

    chatService.deleteStar(loginService.getLoginedUserId(), Integer.parseInt(chatLogId));

    return "redirect:/?roomId=" + roomId;
  }

  /**
   * メッセージ編集
   *
   * @param chatLogId          チャットID
   * @param message            メッセージ
   * @param roomId             部屋ID
   * @param redirectAttributes リダイレクト属性
   * @return メッセージ編集後のメイン画面
   */
  @PostMapping(value = "/main", params = "action=edit")
  public String editMessage(
      @RequestParam(name = "chatLogId") int chatLogId,
      @RequestParam(name = "message") String message,
      @RequestParam(name = "roomId") String roomId,
      Model model, RedirectAttributes redirectAttributes) {
    UserData user = loginService.getLoginedUserInfo();
    if (user == null) {
      return "redirect:/login";
    }
    String userId = user.userId();
    boolean isAdmin = user.isAdmin();
    if (!chatService.isMessageValid(message)) {
      redirectAttributes.addFlashAttribute("errorMessage", "メッセージは" + AppConstants.MAX_MESSAGE_LENGTH + "文字以内で入力してください。");
      return "redirect:/?roomId=" + roomId;
    }
    boolean updated = chatService.updateMessage(chatLogId, userId, message, isAdmin);
    if (!updated) {
      redirectAttributes.addFlashAttribute("errorMessage", "ルーム" + roomId + "のメッセージの更新に失敗しました。");
      return "redirect:/?roomId=" + roomId;
    }
    return "redirect:/?roomId=" + roomId;
  }

  /**
   * メッセージ削除
   *
   * @param chatLogId          チャットID
   * @param roomId             部屋ID
   * @param redirectAttributes リダイレクト属性
   * @param model              モデル
   * @param userId             ユーザーID
   * @param isAdmin            管理者かどうかのフラグ
   * @return メッセージ削除後のメイン画面
   */
  @PostMapping(value = "/main", params = "action=delete")
  public String deleteMessage(@RequestParam(name = "chatLogId") int chatLogId,
      @RequestParam(name = "roomId") String roomId, RedirectAttributes redirectAttributes) {
    UserData user = loginService.getLoginedUserInfo();
    if (user == null) {
      return "redirect:/login";
    }
    String userId = user.userId();
    boolean isAdmin = user != null && user.isAdmin();
    boolean deleted = chatService.deleteMessage(chatLogId, userId, isAdmin);
    if (!deleted) {
      redirectAttributes.addFlashAttribute("errorMessage", "ルーム" + roomId + "のメッセージの削除に失敗しました。");
      return "redirect:/?roomId=" + roomId;
    }
    return "redirect:/?roomId=" + roomId;
  }

  /**
   * リアクション更新
   *
   * @param chatLogId          チャットID
   * @param roomId             部屋ID
   * @param reactionType       リアクションの種類
   * @param redirectAttributes リダイレクト属性
   *
   * @return リアクション更新後のメイン画面
   */
  @PostMapping(value = "/main", params = "action=react")
  public String react(@RequestParam(name = "chatLogId") Integer chatLogId,
      @RequestParam(name = "roomId") String roomId,
      @RequestParam(name = "reactionType") String reactionType,
      RedirectAttributes redirectAttributes) {
    if (!AppConstants.REACTION_LIST.contains(reactionType)) {
      return "redirect:/?roomId=" + roomId;
    }
    UserData user = loginService.getLoginedUserInfo();
    if (user == null) {
      return "redirect:/login";
    }
    if (!chatService.toggleReaction(chatLogId, user.userId(), reactionType)) {
      redirectAttributes.addFlashAttribute("errorMessage", "リアクションの更新に失敗しました。");
      return "redirect:/?roomId=" + roomId;
    }
    return "redirect:/?roomId=" + roomId;
  }

  /**
   * 指定されたメッセージの「見れよ」フラグをON
   * このとき、同一ルーム内で「見れよ」したユーザー以外のすべてのメンバーにメッセージの確認義務が発生します。
   *
   * @param roomId    部屋ID（メイン画面へのアクセス用）
   * @param chatLogId チャットログID
   *
   * @return 「見れよ」フラグがONになった後のメイン画面
   */
  @PostMapping("/lookmeFlgOn")
  public String lookmeFlgOn(@RequestParam(name = "chatLogId") int chatLogId,
      @RequestParam(name = "roomId") String roomId) {

    chatService.lookmeFlgOn(chatLogId); // 「見れよ」をマーク
    chatService.unLookedInsert(chatLogId, roomId, loginService.getLoginedUserId()); // 「見たよ」をマークしていないユーザー一覧をDBに格納

    return "redirect:/?roomId=" + roomId;
  }

  /**
   * 「見たよ」をマーク
   *
   * @param chatLogId チャットID
   * @param roomId    部屋ID（メイン画面へのアクセス用）
   *
   * @return 「見たよ」をマークした後のメイン画面
   */
  @PostMapping("/lookedAndDelete")
  public String lookedAndDelete(@RequestParam(name = "chatLogId") int chatLogId,
      @RequestParam(name = "roomId") String roomId) {

    chatService.lookedAndDelete(chatLogId, loginService.getLoginedUserId());

    return "redirect:/?roomId=" + roomId;
  }

  /**
   * 指定されたメッセージの「見れよ」フラグをOFF
   * このとき、自動的にフラグがOFFにされたメッセージに対する、他ユーザーの確認義務もなくなります。
   *
   * @param roomId    部屋ID（メイン画面へのアクセス用）
   * @param chatLogId チャットログID
   *
   * @return 「見れよ」フラグがOFFになった後のメイン画面
   */
  @PostMapping("/lookmeFlgOff")
  public String lookmeFlgOff(@RequestParam(name = "roomId") String roomId,
      @RequestParam(name = "chatLogId") int chatLogId) {

    chatService.lookmeFlgOff(chatLogId);

    return "redirect:/?roomId=" + roomId;
  }

}
