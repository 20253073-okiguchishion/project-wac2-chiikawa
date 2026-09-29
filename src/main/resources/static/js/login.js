"use strict";
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendButton = document.getElementById("send");
  const elMailAddress = document.getElementById("mailAddress");
  const elPassword = document.getElementById("password");
  const elLoginForm = document.getElementById("loginForm");

  if (window.localStorage.getItem("keepLogin") === "true") {
    elMailAddress.value = window.localStorage.getItem("mailAddress");
    elPassword.value = window.localStorage.getItem("password");
    elLoginForm.submit();
  }

  elMailAddress.addEventListener("keyup", () => {
    if (elMailAddress.value.length === 0 || elPassword.value.length === 0) {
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

  elPassword.addEventListener("keyup", () => {
    if (elPassword.value.length === 0 || elMailAddress.value.length === 0) {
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

function checkKeepLogin() {
  if (document.getElementById("chk").checked) {
    window.localStorage.setItem("mailAddress", document.getElementById("mailAddress").value);
    window.localStorage.setItem("password", document.getElementById("password").value);
    window.localStorage.setItem("keepLogin", true);
  }else if(!document.getElementById("chk").checked){
    window.localStorage.removeItem("mailAddress");
    window.localStorage.removeItem("password");
    window.localStorage.setItem("keepLogin", false);
  }
}

function pushHideButton() {
  var txtPass = document.getElementById("password");
  var btnEye = document.getElementById("buttonEye");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.classList.replace("fa-eye-slash", "fa-eye");
  } else {
    txtPass.type = "text";
    btnEye.classList.replace("fa-eye", "fa-eye-slash");
  }
}

// test
