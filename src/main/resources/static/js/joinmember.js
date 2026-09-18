document.addEventListener("DOMContentLoaded", () => {
  const elSendInput = document.getElementById("send");
  const elHiddenRoomList = document.getElementById("hiddenRoomId");
  const elUserList = document.getElementById("userList");

  elSendInput.value = elHiddenRoomList.getAttribute("value");

  elUserList.addEventListener("change", () => {
    if (elUserList.value) {
      elSendInput.classList.remove("btn-secondary");
      elSendInput.classList.add("btn-primary");
      elSendInput.disabled = false;
    } else {
      elSendInput.classList.remove("btn-primary");
      elSendInput.classList.add("btn-secondary");
      elSendInput.disabled = true;
    }
  });
});
