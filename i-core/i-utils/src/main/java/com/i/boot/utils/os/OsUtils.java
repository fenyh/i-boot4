package com.i.boot.utils.os;

import cn.hutool.system.oshi.CpuInfo;
import cn.hutool.system.oshi.OshiUtil;
import oshi.hardware.*;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/5/21 18:02
 * @description :
 */
public class OsUtils {


    /**
     * 获取系统内存信息
     *
     * @return
     */
    public static GlobalMemory getOsMemory() {
        return OshiUtil.getMemory();
    }

    /**
     * 获取系统总内存
     *
     * @return
     */
    public static Long getOsMemoryTotal() {
        return OshiUtil.getMemory().getTotal();
    }

    /**
     * 获取系统可用内存
     *
     * @return
     */
    public static Long getOsMemoryAvailable() {
        return OshiUtil.getMemory().getAvailable();
    }

    /**
     * 获取系统物理内存
     *
     * @return
     */
    public static List<PhysicalMemory> getOsPhysicalMemory() {
        return OshiUtil.getMemory().getPhysicalMemory();
    }

    /**
     * 获取系统虚拟内存
     *
     * @return
     */
    public static VirtualMemory getOsVirtualMemory() {
        return OshiUtil.getMemory().getVirtualMemory();
    }

    /**
     * 获取系统页大小
     *
     * @return
     */
    public static Long getOsPageSize() {
        return OshiUtil.getMemory().getPageSize();
    }

    /**
     * 获取系统cpu信息
     *
     * @return
     */
    public static CpuInfo getOsCpuInfo() {
        return OshiUtil.getCpuInfo();
    }

    /**
     * 获取系统硬盘信息
     *
     * @return
     */
    public static List<HWDiskStore> getOsDiskStores() {
        return OshiUtil.getDiskStores();
    }

    /**
     * 获取系统网卡信息
     *
     * @return
     */
    public static List<NetworkIF> getOsNetworkIFs() {
        return OshiUtil.getNetworkIFs();
    }
}
