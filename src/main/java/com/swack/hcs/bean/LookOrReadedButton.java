package com.swack.hcs.bean;

/**
 * ログイン中のユーザーにおいて、各チャットが自分のものであるかを管理するBean.
 * 結果によって、「見れよ」または「見たよ」のどちらのボタンを表示するか制御します。
 */
public record LookOrReadedButton(
    /**
     * チャットログID.
     * 各チャットメッセージを一意に識別します。
     */
    int chatLogId,
    /**
     * 自分のチャットであるか.
     * そのチャットが、ログイン中のユーザーであればtrueになります。
     */
    boolean myChat
) {

}
