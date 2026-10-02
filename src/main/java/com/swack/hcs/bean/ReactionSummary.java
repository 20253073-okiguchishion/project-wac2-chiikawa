package com.swack.hcs.bean;

/**
 * リアクションの集計情報を表すレコード
 */
public record ReactionSummary(
  /** リアクション種類 */
    String reactionType,
    /** 何人つけているか */
    int count,
  /** 自分がつけているか */
    boolean own
) {

}
