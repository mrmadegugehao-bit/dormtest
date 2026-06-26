package com.company.housing.entity.common;

import java.util.List;

/**
 * ページングレスポンス VO
 * <p>
 * フロントエンド Element Plus のページネーションコンポーネントに対応した
 * 統一ページング返却構造。
 * <pre>{@code
 * {
 *   "list": [...],
 *   "total": 100,
 *   "page": 1,
 *   "pageSize": 10
 * }
 * }</pre>
 *
 * @param <T> リスト要素の型
 * @author Housing Team
 * @date 2026-06-06
 */
public class PageResult<T> {

    /** データリスト */
    private List<T> list;

    /** 総レコード数 */
    private Long total;

    /** 現在のページ番号 */
    private Integer page;

    /** 1ページあたりの表示件数 */
    private Integer pageSize;

    /**
     * コンストラクタ
     *
     * @param list     データリスト
     * @param total    総レコード数
     * @param page     現在のページ番号
     * @param pageSize 表示件数
     */
    public PageResult(List<T> list, Long total, Integer page, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    // ==================== Getter / Setter ====================

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
