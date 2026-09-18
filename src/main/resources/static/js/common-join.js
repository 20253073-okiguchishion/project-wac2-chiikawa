"use strict";
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendButton = document.getElementById("send");
  const elRoomList = document.getElementById("roomList");
  elRoomList.addEventListener("change", () => {
    if (elRoomList.value) {
      elSendButton.classList.remove("btn-secondary");
      elSendButton.classList.add("btn-primary");
      elSendButton.disabled = false;
    } else {
      elSendButton.classList.remove("btn-primary");
      elSendButton.classList.add("btn-secondary");
      elSendButton.disabled = true;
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
