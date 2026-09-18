document.addEventListener("DOMContentLoaded", () => {
  const elSendInput = document.getElementById("send");
  const elUserList = document.getElementById("hiddenRoomId");

  elSendInput.value = elUserList.getAttribute("value");
  
});
