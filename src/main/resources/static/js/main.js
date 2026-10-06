"use strict";

document.addEventListener("DOMContentLoaded", () => {
  //  共通要素取得
  const elSendButton = document.getElementById("send");
  const elMessage = document.getElementById("message");
  const elMessageForm = document.getElementById("messageForm");
  const elLogArea = document.getElementById("logArea");
  const elUserId = document.querySelector(".hiddenUserId");
  const elUserRole = document.querySelector(".userRole");

  // ログ表示エリアを最下部にスクロール
  if (elLogArea) {
    elLogArea.scrollTop = elLogArea.scrollHeight + 110;
  }

  // 新規メッセージ入力
  if (elMessage && elMessageForm) {
    elMessage.addEventListener("keydown", (e) => {
      if (e.ctrlKey && e.key === "Enter" && e.target.value) {
        elMessageForm.submit();
        e.preventDefault();
      } else if (e.key === "Enter") {
        e.preventDefault(); // Enter単体での誤送信を防ぐ
      }
    });

    const updateSendButtonState = () => {
      const isEmpty = elMessage.value.length === 0;
      elSendButton.disabled = isEmpty;
      elSendButton.style.color = isEmpty ? "rgba(44, 45, 48, 0.75)" : "#ffffff";
      elSendButton.style.backgroundColor = isEmpty ? "#e8e8e8" : "#5865F2";
    };

    updateSendButtonState();
    elMessage.addEventListener("input", updateSendButtonState);
  }

  //メッセージの編集・削除機能
  if (elUserId) {
    const userId = elUserId.textContent.trim();
    const logBoxes = document.querySelectorAll(".log-box-float-button");

    logBoxes.forEach((box) => {
      const editButton = box.querySelector(".edit-button");
      const deleteButton = box.querySelector(".delete-button");
      const cancelButton = box.querySelector(".cancel-button");
      const editFormContainer = box.querySelector(".edit-form");
      const messageText = box.querySelector(".message-text");
      const deleteForm = box.querySelector(".delete-form");
      const logBoxHidden = box.querySelector(".log-boxHiddenUserId");

      if (!logBoxHidden) return;
      const logUserId = logBoxHidden.textContent.trim();

      // ログインユーザーとメッセージの送信者が一致する場合のみボタンを表示
      if (userId === logUserId || elUserRole.textContent === "ADMIN") {
        if (editButton) editButton.style.display = "inline-block";
        if (deleteButton) deleteButton.style.display = "inline-block";
      }

      // 編集モード切り替え
      const showEditMode = () => {
        if (editFormContainer) editFormContainer.style.display = "block";
        if (messageText) messageText.style.display = "none";
      };

      const hideEditMode = () => {
        if (editFormContainer) editFormContainer.style.display = "none";
        if (messageText) messageText.style.display = "inline";
      };

      // 編集ボタン
      if (editButton) editButton.addEventListener("click", showEditMode);
      if (cancelButton) cancelButton.addEventListener("click", hideEditMode);

      // 削除ボタン
      if (deleteButton && deleteForm) {
        deleteButton.addEventListener("click", () => {
          if (confirm("このメッセージを削除しますか？")) {
            deleteForm.submit(); // 独立した削除フォームを安全に送信
          }
        });
      }
    });
  }

  // --- スター機能（Fetch APIによるページ遷移なしの非同期通信） ---
  const starForms = document.querySelectorAll(".log-box-star");

  starForms.forEach((star) => {
    const starButton = star.querySelector(".star-button");
    const starForm = star.querySelector(".star-form");
    const starAction = star.querySelector(".star-action");

    if (!starButton || !starForm || !starAction) return;

    starButton.addEventListener("click", async () => {
      const formData = new FormData(starForm);

      try {
        // 非同期でリクエストを送信
        const response = await fetch(starForm.action, {
          method: "POST",
          body: formData,
        });

        if (!response.ok) throw new Error("通信に失敗しました。");

        // サーバー側の処理完了後、画面の表示を反転させる
        if (starAction.value === "star") {
          starAction.value = "starDelete";
          starButton.textContent = "★";
          starButton.style.color = "gold";
        } else {
          starAction.value = "star";
          starButton.textContent = "☆";
          starButton.style.color = "black";
        }
      } catch (error) {
        console.error("Error:", error);
        alert("スターの状態更新に失敗しました。");
      }
    });
  });
});

// ログアウト
function logout() {
  if (confirm("ログアウトしますか？")) {
    // OKを押した場合のみ、ストレージを削除
    sessionStorage.removeItem("firstVisit");
    window.localStorage.removeItem("mailAddress");
    window.localStorage.removeItem("password");
    window.localStorage.setItem("keepLogin", "false");
    const elLogoutForm = document.getElementById("logoutForm");
    if (elLogoutForm) {
      elLogoutForm.submit();
    }
  }
}

//ローディング画面の処理
window.addEventListener("DOMContentLoaded", function () {
  const loadingElement = document.getElementById("loading");
  //ローディング画面を表示する関数
  function showLoading() {
    loadingElement.style.transition = "opacity .6s ease, visibility .6s ease";
    loadingElement.style.visibility = "visible";
    requestAnimationFrame(() => {
      loadingElement.style.opacity = 1;
    });
  }
  // ローディング画面を非表示にする関数
  function hideLoading() {
    loadingElement.style.transition = "opacity .6s ease, visibility .6s ease";
    loadingElement.style.opacity = 0;
    loadingElement.style.visibility = "hidden";
  }
  // ページが初回訪問かどうかをセッションストレージで確認
  if (!sessionStorage.getItem("firstVisit")) {
    // 初回訪問の場合、セッションストレージにフラグをセット
    sessionStorage.setItem("firstVisit", "true");
    //HTMLのクラス"hidden"を削除
    loadingElement.classList.remove("hidden");
    //文字ランダム表示
    const loadingTextElement = loadingElement.querySelector(".loadingtext");
    if (loadingTextElement) {
      const loadingMessages = [
        "ようこそswackへ",
        "データを読み込んでいます...",
        "今日も素晴らしい一日を！",
        "👦ままー😭ブレインロットやりたい‼️",
        "🫲😁🫱シックス⁉️セブ〜ン✨",
      ];
      const randomMessage = Math.floor(Math.random() * loadingMessages.length);
      loadingTextElement.textContent = loadingMessages[randomMessage];
    }
    // ローディング画面を表示し、2.5秒後に非表示にする
    showLoading();
    setTimeout(function () {
      hideLoading();
    }, 2500);
  }
});

document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll(".reaction-btn").forEach((button) => {
    const form = button.closest("form");
    const chatLogId = form.querySelector('input[name="chatLogId"]').value;
    const userId = form.querySelector('input[name="currentUserId"]').value;
    const reactionKey = button.value; // 'thumbsup' などの英語キーが取得されます
    const span = button.querySelector("span");

    // ユーザーID、チャットID、英語キーを組み合わせて別アカウントと完全に分離
    const storageKey = `reaction_${userId}_${chatLogId}_${reactionKey}`;
    const savedState = localStorage.getItem(storageKey);

    if (savedState) {
      const data = JSON.parse(savedState);
      button.setAttribute("data-user-reacted", data.isReacted ? "true" : "false");
      span.textContent = data.count;
      if (data.isReacted) {
        button.classList.add("active");
      }
    } else {
      button.setAttribute("data-user-reacted", "false");
      button.classList.remove("active");
      span.textContent = "0";
    }
  });
});

document.querySelectorAll(".reaction-btn").forEach((button) => {
  button.addEventListener("click", function (e) {
    e.preventDefault(); // 画面白紙化バグ・リロードの動きを完全に阻止

    const btn = this;
    const form = btn.closest("form");
    const span = btn.querySelector("span");
    const chatLogId = form.querySelector('input[name="chatLogId"]').value;
    const userId = form.querySelector('input[name="currentUserId"]').value;
    const reactionKey = btn.value; // 'thumbsup' などの英語キー

    let currentCount = parseInt(span.textContent) || 0;
    const isReacted = btn.getAttribute("data-user-reacted") === "true";

    if (isReacted) {
      currentCount = Math.max(0, currentCount - 1);
      btn.setAttribute("data-user-reacted", "false");
      btn.classList.remove("active");
    } else {
      currentCount += 1;
      btn.setAttribute("data-user-reacted", "true");
      btn.classList.add("active");
    }
    span.textContent = currentCount;

    // 2. ユーザー別、キー文字列別でローカルストレージに記憶（リロード対策）
    const storageKey = `reaction_${userId}_${chatLogId}_${reactionKey}`;
    localStorage.setItem(
      storageKey,
      JSON.stringify({
        isReacted: !isReacted,
        count: currentCount,
      })
    );

    // 3. バックエンドへ非同期送信
    const formData = new FormData(form);
    // サーバーが受け付ける英語の文字列（thumbsupなど）を正確に追加
    formData.append("reactionType", reactionKey);

    fetch(form.action, {
      method: "POST",
      body: formData,
    });
  });
});
