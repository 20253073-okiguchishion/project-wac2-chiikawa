"use strict"
document.addEventListener("DOMContentLoaded", () => {
  const elNewPassword = document.getElementById("newpassword");
  const elCurrentPassword = document.getElementById("currentpassword");
  const elConfirmPassword = document.getElementById("confirmpassword");
  const elSendButton = document.getElementById("send");

    elNewPassword.addEventListener("keyup", () => {
      if (
        elNewPassword.value.length === 0 ||
        elCurrentPassword.value.length === 0 ||
        elConfirmPassword.value.length === 0
      ) {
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

    elCurrentPassword.addEventListener("keyup", () => {
      if (
        elNewPassword.value.length === 0 ||
        elCurrentPassword.value.length === 0 ||
        elConfirmPassword.value.length === 0
      ) {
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

    elConfirmPassword.addEventListener("keyup", () => {
      if (
        elNewPassword.value.length === 0 ||
        elCurrentPassword.value.length === 0 ||
        elConfirmPassword.value.length === 0
      ) {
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

})




function pushHideButton1() {
  var txtPass = document.getElementById("currentpassword");
  var btnEye = document.getElementById("buttonEye1");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.classList.replace("fa-eye-slash", "fa-eye");
  } else {
    txtPass.type = "text";
    btnEye.classList.replace("fa-eye", "fa-eye-slash");
  }
}

function pushHideButton2() {
  var txtPass = document.getElementById("newpassword");
  var btnEye = document.getElementById("buttonEye2");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.classList.replace("fa-eye-slash", "fa-eye");
  } else {
    txtPass.type = "text";
    btnEye.classList.replace("fa-eye", "fa-eye-slash");
  }
}

function pushHideButton3() {
  var txtPass = document.getElementById("confirmpassword");
  var btnEye = document.getElementById("buttonEye3");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.classList.replace("fa-eye-slash", "fa-eye");
  } else {
    txtPass.type = "text";
    btnEye.classList.replace("fa-eye", "fa-eye-slash");
  }
}
