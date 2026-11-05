package com.office.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * 工具类单元测试：MD5、分页、单号生成
 */
public class UtilTest {

    /**
     * MD5 加密：123456 应加密为固定密文
     */
    @Test
    public void testMd5() {
        String cipher = MD5Util.md5("123456");
        Assert.assertEquals("e10adc3949ba59abbe56e057f20f883e", cipher);
    }

    /**
     * MD5 校验
     */
    @Test
    public void testVerify() {
        Assert.assertTrue(MD5Util.verify("123456", MD5Util.md5("123456")));
        Assert.assertFalse(MD5Util.verify("654321", MD5Util.md5("123456")));
    }

    /**
     * 分页工具：页码、总页数、起始下标
     */
    @Test
    public void testPageUtil() {
        PageUtil<String> page = new PageUtil<>(2, 10);
        page.setTotalCount(35);
        Assert.assertEquals(2, page.getPageNum());
        Assert.assertEquals(4, page.getTotalPage());
        Assert.assertEquals(10, page.getStartIndex());
        Assert.assertTrue(page.isHasNext());
        Assert.assertTrue(page.isHasPrev());
    }

    /**
     * 分页工具：非法页码与每页条数会被规范化
     */
    @Test
    public void testPageUtilNormalize() {
        PageUtil<String> page = new PageUtil<>(-5, 999);
        Assert.assertEquals(1, page.getPageNum());
        Assert.assertEquals(PageUtil.DEFAULT_PAGE_SIZE, page.getPageSize());

        page.setTotalCount(0);
        Assert.assertEquals(1, page.getTotalPage());
    }

    /**
     * 单号生成：前缀正确且唯一
     */
    @Test
    public void testGenerateNo() {
        String applyNo = UUIDUtil.applyNo();
        Assert.assertTrue(applyNo.startsWith("AP"));
        Assert.assertEquals(20, applyNo.length());

        String purchaseNo = UUIDUtil.purchaseNo();
        Assert.assertTrue(purchaseNo.startsWith("PR"));

        Assert.assertNotEquals(UUIDUtil.returnNo(), UUIDUtil.returnNo());
        Assert.assertTrue(UUIDUtil.scrapNo().startsWith("SC"));
    }
}
