<%@ include file="/common/taglib.jsp" %>
<%-- 【新增】库存管理：物品入库表单（提交后事务增加库存） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>物品入库</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">物品入库</h3>

    <div class="alert alert-success">
        入库将在事务中增加对应物品库存；若该物品尚未建立库存记录，系统会自动补建台账。
    </div>

    <form action="${pageContext.request.contextPath}/stock/inbound" method="post"
          onsubmit="return validateForm();">
        <table class="form-table">
            <tr>
                <th><span class="required">*</span>入库物品</th>
                <td>
                    <select name="goodsId" id="goodsSelect" required onchange="showStock()">
                        <option value="">请选择物品</option>
                        <c:forEach items="${goodsList}" var="g">
                            <option value="${g.id}"
                                    data-stock="${empty g.stockNum ? 0 : g.stockNum}"
                                    data-unit="${g.unit}">
                                    ${g.goodsName}（当前库存 ${empty g.stockNum ? 0 : g.stockNum} ${g.unit}）
                            </option>
                        </c:forEach>
                    </select>
                </td>
            </tr>
            <tr>
                <th>当前库存</th>
                <td><span id="stockText" style="color:#6b7280">请先选择物品</span></td>
            </tr>
            <tr>
                <th><span class="required">*</span>入库数量</th>
                <td>
                    <input type="number" name="num" id="numInput" value="1" min="1" required>
                    <span id="unitText" style="color:#6b7280;font-size:13px;margin-left:6px"></span>
                </td>
            </tr>
            <tr>
                <th>入库备注</th>
                <td><textarea name="remark" placeholder="如采购到货、盘盈入库等"></textarea></td>
            </tr>
        </table>
        <div class="form-footer">
            <button class="btn" type="submit">提交入库</button>
            <a class="btn btn-default" href="${pageContext.request.contextPath}/stock/list">返回库存列表</a>
        </div>
    </form>
</div>

<script>
    /** 展示所选物品当前库存与单位 */
    function showStock() {
        var select = document.getElementById('goodsSelect');
        var option = select.options[select.selectedIndex];
        var stock = option.getAttribute('data-stock');
        var unit = option.getAttribute('data-unit');
        if (stock === null) {
            document.getElementById('stockText').innerText = '请先选择物品';
            document.getElementById('unitText').innerText = '';
            return;
        }
        document.getElementById('stockText').innerText = stock + ' ' + (unit || '');
        document.getElementById('unitText').innerText = unit || '';
    }

    /** 提交前校验 */
    function validateForm() {
        var select = document.getElementById('goodsSelect');
        if (!select.value) {
            alert('请选择入库物品');
            return false;
        }
        var num = parseInt(document.getElementById('numInput').value, 10);
        if (isNaN(num) || num <= 0) {
            alert('入库数量必须大于 0');
            return false;
        }
        return confirm('确认入库 ' + num + ' 件？入库后库存将立即增加。');
    }
</script>
</body>
</html>
