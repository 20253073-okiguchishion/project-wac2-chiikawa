"use strict";
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendInput = document.getElementById("send");
  const elMailAddress = document.getElementById("mailAddress");
  const elPassword = document.getElementById("password");

  elMailAddress.addEventListener("keyup", () => {
    if (elMailAddress.value.length === 0 || elPassword.value.length === 0) {
      // メッセージ入力欄が空の場合、送信ボタンを無効化
      elSendInput.style.color = "rgba(44, 45, 48, 0.75)";
      elSendInput.style.backgroundColor = "#ffffff";
      elSendInput.disabled = true;
    } else {
      // メッセージ入力欄にテキストがある場合、送信ボタンを有効化
      elSendInput.style.color = "#ffffff";
      elSendInput.style.backgroundColor = "rgb(0, 136, 255)";
      elSendInput.disabled = false;
    }
  });

  elPassword.addEventListener("keyup", () => {
    if (elPassword.value.length === 0 || elMailAddress.value.length === 0) {
      // メッセージ入力欄が空の場合、送信ボタンを無効化
      elSendInput.style.color = "rgba(44, 45, 48, 0.75)";
      elSendInput.style.backgroundColor = "#ffffff";
      elSendInput.disabled = true;
    } else {
      // メッセージ入力欄にテキストがある場合、送信ボタンを有効化
      elSendInput.style.color = "#ffffff";
      elSendInput.style.backgroundColor = "rgb(0, 136, 255)";
      elSendInput.disabled = false;
    }
  });
});
