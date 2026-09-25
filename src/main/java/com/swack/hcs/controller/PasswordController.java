package com.swack.hcs.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.swack.hcs.service.UserService;
import com.swack.hcs.util.Loggable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@Controller
public class PasswordController implements Loggable {

  @Autowired
  private UserService userService;

  @GetMapping("/changepassword")
  public String get() {
    return "changepassword";
  }

  @PostMapping("/changepassword")
  public String post(@RequestParam(name = "currentpassword") String currentpassword,
      @RequestParam(name = "newpassword") String newpassword,
      @RequestParam(name = "confirmpassword") String confirmpassword) {
    log().info("[changepassword:post]currentpassword:" + currentpassword);
    log().info("[changepassword:post]newpassword:" + newpassword);
    log().info("[changepassword:post]confirmpassword:" + confirmpassword);

      return "changepassword";
  }


}
