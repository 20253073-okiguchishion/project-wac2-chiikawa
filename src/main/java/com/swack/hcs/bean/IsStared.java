package com.swack.hcs.bean;

/**
 * そのユーザーがそのメッセージにスターをつけたかを管理するBean.
 * （イメージ：このユーザー、このメッセージにスターをつけている？）
 */
public record IsStared(
    /**
    * ユーザID.
    * ユーザーを一意に識別するためのIDです。
    */
    String userId,
    /**
    * チャットログID.
    * 各チャットメッセージを一意に識別します。
    */
    int chatLogId,
    /**
     * スターがついているか.
     * スターがついていればtrueとなります。
     */
    boolean isStared
) {

}
