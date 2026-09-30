"use strict";

// ドキュメントが完全に読み込まれた後に実行されるイベントリスナー
document.addEventListener("DOMContentLoaded", () => {
  // HTML要素を変数に代入
  const elSendButton = document.getElementById("send");
  const elMessage = document.getElementById("message");
  const elMessageForm = document.getElementById("messageForm");
  const elLogArea = document.getElementById("logArea");

  // ログ表示エリアをページの最下部にスクロール
  elLogArea.scrollTop = elLogArea.scrollHeight + 110;

  // メッセージ入力欄でキーボード操作が行われたときのイベントリスナー
  elMessage.addEventListener("keydown", (e) => {
    if (e.ctrlKey && e.key === "Enter" && e.target.value) {
      // Ctrl + Enterが押された場合、フォームを送信
      elMessageForm.submit();
      e.preventDefault(); // デフォルトのイベントをキャンセル
    } else if (e.key === "Enter") {
      // Enterキーだけが押された場合は、デフォルトの送信動作をキャンセル
      e.preventDefault();
    }
  });

  // 送信ボタンの状態を更新する関数
  function updateSendButtonState() {
    if (elMessage.value.length === 0) {
      // メッセージ入力欄が空の場合、送信ボタンを無効化
      elSendButton.style.color = "rgba(44, 45, 48, 0.75)";
      elSendButton.style.backgroundColor = "#e8e8e8";
      elSendButton.disabled = true;
    } else {
      // メッセージ入力欄にテキストがある場合、送信ボタンを有効化
      elSendButton.style.color = "#ffffff";
      elSendButton.style.backgroundColor = "#5865F2";
      elSendButton.disabled = false;
    }
  }

  // ページの初期状態設定
  updateSendButtonState();

  // メッセージ入力欄の内容が変更されたときのイベントリスナー
  elMessage.addEventListener("input", () => {
    updateSendButtonState();
  });

  // メッセージ編集変数
  const logForms = document.querySelectorAll(".log-box-float-button");

  //ユーザーが一致しているとき編集ボタンdisplay切り替え 変数
  const userId = document.querySelector(".hiddenUserId").textContent;

  //メッセージ編集 表示・非表示切り替え
  logForms.forEach((editform) => {
    //メッセージ編集 変数
    const editButton = editform.querySelector(".edit-button");
    const cancelButton = editform.querySelector(".cancel-button");
    const editForm = editform.querySelector(".edit-form");
    const messageText = editform.querySelector(".message-text");

    const logUserId = editform.querySelector(".log-boxHiddenUserId").textContent;

    //ユーザーが一致しているとき編集ボタンdisplay切り替え display:inline
    if (userId === logUserId) {
      editButton.style.display = "inline";
    } else {
      editButton.style.display = "none";
    }

    const toggleEditMode = () => {
      if (editForm.style.display === "none") {
        editForm.style.display = "block";
        if (messageText) messageText.style.display = "none";
      } else {
        editForm.style.display = "none";
        if (messageText) messageText.style.display = "inline"; // キャンセル時は戻す
      }
    };

    // 編集・キャンセルボタン
    if (editButton && editForm) {
      editButton.addEventListener("click", toggleEditMode);
    }
    if (cancelButton && editForm) {
      cancelButton.addEventListener("click", toggleEditMode);
    }
  });

  //starカラー切り替え
  const starFroms = document.querySelectorAll(".log-box-star");


  starFroms.forEach((star) => {
    const starButton = star.querySelector(".star-button");
    const starForm = star.querySelector(".star-form")
    const starAction = star.querySelector(".star-action");
    const starChatLogId = star.querySelector(".star-chatLogId");
    const starRoomId = star.querySelector(".star-roomId");

    // クリックイベント
    starButton.addEventListener("click", function () {
      // valueが 'star' の場合
      if (starButton.value === "star") {
        starButton.value = "starDelete";
        starAction.value = "star";
        starButton.textContent = "★";
        starButton.style.color = "gold"
      }
      // valueが 'starDelete' の場合
      else {
        starButton.value = "star";
        starAction.value = "starDelete"
        starButton.textContent = "☆";
        starButton.style.color = "black"
      }
      starForm.submit();

      // コンソールで現在の値を確認（デバッグ用）
      console.log("現在のvalue:", starAction.value);
      console.log("chatlogId", starChatLogId.value);
      console.log("roomId", starRoomId.value);
    });
  });


  //starカラー切り替え
  //starForms 変数
  // const falseStarForms = document.querySelectorAll(".log-box-star-false");;
  // const trueStarForms = document.querySelectorAll(".log-box-star-true");

  // falseStarForms.forEach((starform) => {
  //   //star 変数
  //   const falseStarSubmit = starform.querySelector(".false-star-submit");
  //   const trueStarSubmit = starform.querySelector(".true-star-submit");

  //   const falseToggleStarMode = () => {
  //     if (falseStarForms.style.display = "inline") {
  //       falseStarForms.style.display = "none";
  //       trueStarForms.style.display = "inline";
  //     }
  //     // else if (falseStarForm.style.display = "none") {
  //     //   falseStarForm.style.display = "inline";
  //     //   trueStarForm.style.display = "none";
  //     // }
  //   }

  //   const trueToggleStarMode = () => {
  //     if ((trueStarForms.style.display = "inline")) {
  //       trueStarForms.style.display = "none";
  //       falseStarForms.style.display = "inline";
  //     }
  //     // else if ((trueStarForm.style.display = "none")) {
  //     //   trueStarForm.style.display = "inline";
  //     //   falseStarForm.style.display = "none";
  //     // }
  //   }

  //   //starボタン
  //   if (falseStarSubmit) {
  //     falseStarSubmit.addEventListener("click", falseToggleStarMode);
  //   }
  //   if (trueStarSubmit) {
  //     trueStarSubmit.addEventListener("click", trueToggleStarMode);
  //   }
  // })

  // trueStarForms.forEach((starform) => {
  //   //star 変数
  //   const falseStarSubmit = starform.querySelector(".false-star-submit");
  //   const trueStarSubmit = starform.querySelector(".true-star-submit");

  //   const falseToggleStarMode = () => {
  //     if ((falseStarForms.style.display = "inline")) {
  //       falseStarForms.style.display = "none";
  //       trueStarForms.style.display = "inline";
  //     }
  //     // else if (falseStarForm.style.display = "none") {
  //     //   falseStarForm.style.display = "inline";
  //     //   trueStarForm.style.display = "none";
  //     // }
  //   };

  //   const trueToggleStarMode = () => {
  //     if ((trueStarForms.style.display = "inline")) {
  //       trueStarForms.style.display = "none";
  //       falseStarForms.style.display = "inline";
  //     }
  //     // else if ((trueStarForm.style.display = "none")) {
  //     //   trueStarForm.style.display = "inline";
  //     //   falseStarForm.style.display = "none";
  //     // }
  //   };

  //   //starボタン
  //   if (falseStarSubmit) {
  //     falseStarSubmit.addEventListener("click", falseToggleStarMode);
  //   }
  //   if (trueStarSubmit ) {
  //     trueStarSubmit.addEventListener("click", trueToggleStarMode);
  //   }
  // });
});

// ログアウト処理を行う関数
function logout() {
  const elLogoutForm = document.getElementById("logoutForm");
  window.localStorage.removeItem("mailAddress");
  window.localStorage.removeItem("password");
  window.localStorage.setItem("keepLogin", false);
  elLogoutForm.submit();
}
