package com.swack.hcs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CreditController {

  /**
   * クレジット表記ページ表示
   *
   * @return クレジット表記ページ
   */
  @GetMapping("/credit")
  public String get() {
    return "credit";
  }

}
