function pushHideButton1() {
  var txtPass = document.getElementById("currentpassword");
  var btnEye = document.getElementById("buttonEye1");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.className = "fa fa-eye";
  } else {
    txtPass.type = "text";
    btnEye.className = "fa fa-eye-slash";
  }
}
function pushHideButton2() {
  var txtPass = document.getElementById("newpassword");
  var btnEye = document.getElementById("buttonEye2");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.className = "fa fa-eye";
  } else {
    txtPass.type = "text";
    btnEye.className = "fa fa-eye-slash";
  }
}
function pushHideButton3() {
  var txtPass = document.getElementById("confirmpassword");
  var btnEye = document.getElementById("buttonEye3");
  if (txtPass.type === "text") {
    txtPass.type = "password";
    btnEye.className = "fa fa-eye";
  } else {
    txtPass.type = "text";
    btnEye.className = "fa fa-eye-slash";
  }
}
