package com.office.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 单号生成工具类
 * 规则：前缀 + yyyyMMddHHmmss + 4 位随机数，如 PR202611031423010238
 * 适用于：采购单号 PR、领用申请单号 AP、归还单号 RT、报废单号 SC
 */
public class UUIDUtil {

    /**
     * 4 位循环数，降低同一秒内的重复概率
     */
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    /**
     * 生成业务单号
     *
     * @param prefix 单号前缀，如 PR / AP / RT / SC
     */
    public static String generateNo(String prefix) {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = Math.abs(SEQ.getAndIncrement() % 10000);
        return String.format("%s%s%04d", prefix == null ? "" : prefix, time, seq);
    }

    /**
     * 采购单号
     */
    public static String purchaseNo() {
        return generateNo("PR");
    }

    /**
     * 领用/借用申请单号
     */
    public static String applyNo() {
        return generateNo("AP");
    }

    /**
     * 归还单号
     */
    public static String returnNo() {
        return generateNo("RT");
    }

    /**
     * 报废单号
     */
    public static String scrapNo() {
        return generateNo("SC");
    }

    /**
     * 32 位无横线 UUID，用于其他唯一标识
     */
    public static String uuid32() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
