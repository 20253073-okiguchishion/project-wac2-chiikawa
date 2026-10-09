"use strict";
// document.addEventListener("DOMContentLoaded", () => {
//   // 要素取得
//   const elDeleteUserList = document.querySelectorAll(".deleteUserList");
//   const elLockUserList = document.querySelectorAll(".lockUserList");
//   const elDeleteSendButton = document.getElementById("deleteSend");
//   const elUnlockSendButton = document.getElementById("unlockSend");

//   // マルチプルセレクト活性非活性
//   elDeleteUserList.addEventListener("click", (e) => {
//     if (elDeleteUserList.checked) {
//       elDeleteSendButton.disabled = false;
//       elDeleteSendButton.classList.remove("btn-secondary");
//       elDeleteSendButton.classList.add("btn-primary");
//     } else {
//       elDeleteSendButton.disabled = true;
//       elDeleteSendButton.classList.remove("btn-primary");
//       elDeleteSendButton.classList.add("btn-secondary");
//     }
//   });

//   elLockUserList.addEventListener("click", (e) => {
//     if (elLockUserList.checked) {
//       elUnlockSendButton.disabled = false;
//       elUnlockSendButton.classList.remove("btn-secondary");
//       elUnlockSendButton.classList.add("btn-primary");
//     } else {
//       elUnlockSendButton.disabled = true;
//       elUnlockSendButton.classList.remove("btn-primary");
//       elUnlockSendButton.classList.add("btn-secondary");
//     }
//   });
// });
//マルチプルセレクト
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

$(document).ready(function () {
  // 1. ユーザー強制退会の制御
  const $deleteList = $("#deleteUserList");
  const $deleteBtn = $("#deleteSend");
  if ($deleteList.length && $deleteBtn.length) {
    $deleteList.on("change", function () {
      const selectedValues = $deleteList.multipleSelect("getSelects");
      if (selectedValues.length > 0) {
        $deleteBtn.prop("disabled", false);
      } else {
        $deleteBtn.prop("disabled", true);
      }
    });
  }

  // 2. ユーザーロック解除の制御
  const $lockList = $("#lockUserList");
  const $lockBtn = $("#unlockSend");
  if ($lockList.length && $lockBtn.length) {
    $lockList.on("change", function () {
      const selectedValues = $lockList.multipleSelect("getSelects");

      if (selectedValues.length > 0) {
        $lockBtn.prop("disabled", false);
      } else {
        $lockBtn.prop("disabled", true);
      }
    });
  }
});
