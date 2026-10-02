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

  //メッセージ編集機能
  // メッセージ編集・削除
  const logForms = document.querySelectorAll(".log-box-float-button");

  //ユーザーが一致しているとき編集ボタン,削除ボタンdisplay切り替え 変数
  const userId = document.querySelector(".hiddenUserId").textContent;

  //メッセージ編集・削除ボタン 表示・非表示切り替え
  logForms.forEach((editform) => {
    //メッセージ編集・削除 変数
    const editButton = editform.querySelector(".edit-button");
    const cancelButton = editform.querySelector(".cancel-button");
    const editForm = editform.querySelector(".edit-form");
    const messageText = editform.querySelector(".message-text");
    const deleteButton = editform.querySelector(".delete-button");
    const buttonForm = editform.querySelector(".button-form");

    const logUserId = editform.querySelector(".log-boxHiddenUserId").textContent;

    //ユーザーが一致しているとき編集・削除ボタンdisplay切り替え display:inline
    if (userId === logUserId) {
      editButton.style.display = "inline";
      deleteButton.style.display = "inline";
    } else {
      editButton.style.display = "none";
      deleteButton.style.display = "none";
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

    const toggleDeleteMode = () => {
      if (confirm("このメッセージを削除しますか？")) {
        buttonForm.submit(); // フォームを送信して削除処理を実行
        editButton.style.display = "none";
        deleteButton.style.display = "none";
      }
    };

    // 削除ボタン
    if (deleteButton) {
      deleteButton.addEventListener("click", toggleDeleteMode);
    }

    // 編集・キャンセルボタン
    if (editButton && editForm) {
      editButton.addEventListener("click", toggleEditMode);
    }
    if (cancelButton && editForm) {
      cancelButton.addEventListener("click", toggleEditMode);
    }
  });

  //starカラー切り替え
  const starForms = document.querySelectorAll(".log-box-star");

  starForms.forEach((star) => {
    const starButton = star.querySelector(".star-button");
    const starForm = star.querySelector(".star-form");
    const starAction = star.querySelector(".star-action");
    const starChatLogId = star.querySelector(".star-chatLogId");
    const starRoomId = star.querySelector(".star-roomId");

    // クリックイベント
    starButton.addEventListener("click", function () {
      // フォーム送信
      starForm.submit();
      // スターの状態を切り替える
      if (starAction.value === "star") {
        starAction.value = "starDelete";
        starButton.textContent = "★"; // スターをオンにする
        starButton.style.color = "gold"; // スターの色をゴールドに変更
      } else if (starAction.value === "starDelete") {
        starAction.value = "star";
        starButton.textContent = "☆"; // スターをオフにする
        starButton.style.color = "black"; // スターの色を黒に変更
      }
      //test
      console.log("action", starAction.value);
      console.log("chatlogId", starChatLogId.value);
      console.log("roomId", starRoomId.value);
    });
  });
});

// ログアウト処理を行う関数
function logout() {
  const elLogoutForm = document.getElementById("logoutForm");
  window.localStorage.removeItem("mailAddress");
  window.localStorage.removeItem("password");
  window.localStorage.setItem("keepLogin", false);
  elLogoutForm.submit();
}

//ローディング画面の処理
window.addEventListener('DOMContentLoaded', function() {
  const loadingElement = document.getElementById('loading');
  // ローディング画面を非表示にする関数
  function hideLoading() {
    loadingElement.style.transition = 'opacity .6s ease, visibility .6s ease';
    loadingElement.style.opacity = 0;
    loadingElement.style.visibility = 'hidden';
  }
  // ページが初回訪問かどうかをセッションストレージで確認
  if (!sessionStorage.getItem('firstVisit')) {
    // 初回訪問の場合、セッションストレージにフラグをセット
    sessionStorage.setItem('firstVisit', 'true');
    loadingElement.classList.add("is-active");
    // ローディング画面を表示し、4秒後に非表示にする
    setTimeout(function() {
      hideLoading();
    }, 4000);
  }
});
