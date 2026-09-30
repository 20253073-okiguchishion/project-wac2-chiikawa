package com.swack.hcs.bean;

/**
 * （管理者専用）ユーザー情報管理Bean
 * 管理者にしかできない、強制退会、アカウントロック解除を行うため、ユーザーIDとユーザー名の組を保持します。
 * （管理者は画面でユーザー名を選択、バック側にはユーザーIDが送られます。）
 */
public record AdminUserData(
    /**
     * ユーザID.
     * ユーザーを一意に識別するためのIDです。
     */
    String userId,
    /**
     * ユーザ名.
     * ユーザーの名前です。
     */
    String userName
) {

}
