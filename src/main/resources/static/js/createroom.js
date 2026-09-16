"use strict";
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendButton = document.getElementById("send");
  const elName = document.getElementById("name");
  const elCheckBox = document.getElementById("chk");

  elCheckBox.addEventListener("change", (e) => {
    if (elCheckBox.checked) {
      document.getElementById("pageTitle").textContent = "プライベートルームを作成する";
      document.getElementById("check_label").textContent = "プライベート";
      document.getElementById("check_text").textContent =
        "このルームは、招待によってのみ参加または確認することができます。";
    } else {
      document.getElementById("pageTitle").textContent = "ルームを作成する";
      document.getElementById("check_label").textContent = "パブリック";
      document.getElementById("check_text").textContent =
        "このルームは、ワークスペースのメンバーであれば誰でも閲覧・参加することができます。";
    }
  });

  elName.addEventListener("keyup", () => {
    if (elName.value.length === 0) {
      // メッセージ入力欄が空の場合、送信ボタンを無効化
      elSendButton.style.color = "rgba(44, 45, 48, 0.75)";
      elSendButton.style.backgroundColor = "#e8e8e8";
      elSendButton.disabled = true;
    } else {
      // メッセージ入力欄にテキストがある場合、送信ボタンを有効化
      elSendButton.style.color = "#ffffff";
      elSendButton.style.backgroundColor = "#008952";
      elSendButton.disabled = false;
    }
  });
});

$(function () {
  $("select").multipleSelect({
    width: 200,
    formatSelectAll: function () {
      return "すべて";
    },
    formatAllSelected: function () {
      return "全て選択されています";
    },
  });
});
