package com.swack.hcs.bean;

/**
 * 「見れよ」がマークされているメッセージに「見たよ」をマークしていないメッセージの数を管理するBean.
 * ユーザーごと、ルームごとに保持します。
 */
public record MustLookCount(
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
     * 「見たよ」をマークしていないメッセージの数
     * 「見れよ」に対する「見たよ」をマークしていないメッセージの数をカウントし、保持します。
     */
    int mustLookCount
) {

}
