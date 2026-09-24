"use strict";
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendButton = document.getElementById("send");
  const elRadio = document.querySelectorAll("input[name='targetUserId']");

  // ラジオボタンが選択されていない場合は送信ボタンを無効化する
  elRadio.forEach((radio) => {
    radio.addEventListener("change", (e) => {
      if (e.target.value.length === 0) {
        // 空の場合：primaryを消して、secondary（グレー）にする
        elSendButton.classList.remove("btn-primary");
      elSendButton.classList.add("btn-secondary");
      elSendButton.disabled = true;
    } else {
      // 入力あり：secondaryを消して、primary（青）に戻す
      elSendButton.classList.remove("btn-secondary");
      elSendButton.classList.add("btn-primary");
      elSendButton.disabled = false;
    }
    });
  });
});
