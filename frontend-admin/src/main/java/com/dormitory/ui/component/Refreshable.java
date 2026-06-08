package com.dormitory.ui.component;

/**
 * 可刷新面板接口
 * 实现此接口的面板在切换显示时会自动调用refreshData()方法
 */
public interface Refreshable {

    /**
     * 刷新面板数据
     */
    void refreshData();
}
