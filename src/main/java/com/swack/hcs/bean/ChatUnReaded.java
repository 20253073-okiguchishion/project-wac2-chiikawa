package com.swack.hcs.bean;

/**
 * ユーザーごと、ルームごとに未読のメッセージ数を管理するBean.
 * ユーザー名、ルーム名、未読メッセージ数を保持します。
 */
public record ChatUnReaded(
    /**
     * ユーザID.
     * ユーザーを一意に識別するためのIDです。
     */
    String userId,
    /**
     * ルームID.
     * 各チャットルームを一意に識別します。
     */
    String roomId,
    /**
     * 未読メッセージ数
     * 未読のメッセージの数をカウントし保持します。
     */
    int unReadCount) {

}
