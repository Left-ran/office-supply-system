<%@ include file="/common/taglib.jsp" %>
<%-- 领用管理：提交领用申请（【精简改造】去掉借用与贵重物品判断，仅保留领用） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>提交领用申请</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">提交领用申请</h3>

    <div class="alert alert-success">
        提交后将进入<b>待审批</b>状态；管理人员在【审批管理】中同意后系统自动扣减库存，驳回则库存不变。
    </div>

    <form action="${pageContext.request.contextPath}/apply/submit" method="post" id="applyForm"
          onsubmit="return validateForm();">
        <table class="form-table">
            <tr>
                <th>申请事由</th>
                <td><textarea name="reason" placeholder="请简要说明领用用途"></textarea></td>
            </tr>
            <tr>
                <th>备注</th>
                <td><textarea name="remark" placeholder="其他需要说明的信息"></textarea></td>
            </tr>
        </table>

        <h4 class="section-title">领用明细</h4>
        <table class="item-table" id="itemTable">
            <thead>
            <tr>
                <th style="width:48%">物品</th>
                <th style="width:14%">单价(元)</th>
                <th style="width:14%">申请数量</th>
                <th style="width:16%">小计(元)</th>
                <th style="width:8%">操作</th>
            </tr>
            </thead>
            <tbody id="itemBody"></tbody>
        </table>
        <div style="margin-top:12px">
            <button type="button" class="btn btn-default" onclick="addRow()">+ 添加明细行</button>
            <span style="margin-left:16px;color:#6b7280;font-size:15px">
                合计金额：<b id="totalAmount" style="color:#1677ff">0.00</b> 元
            </span>
        </div>

        <div class="form-footer" style="padding-left:0">
            <button class="btn" type="submit">提交申请</button>
            <a class="btn btn-default" href="${pageContext.request.contextPath}/apply/list">返回列表</a>
        </div>
    </form>
</div>

<script>
    // 可选物品数据：仅需 id / 名称 / 单价 / 单位 / 库存
    var goodsData = [
        <c:forEach items="${goodsList}" var="g" varStatus="st">
        {
            id: ${g.id},
            name: '${g.goodsName}',
            price: ${empty g.price ? 0 : g.price},
            unit: '${g.unit}',
            stock: ${empty g.stockNum ? 0 : g.stockNum}
        }${st.last ? '' : ','}
        </c:forEach>
    ];

    /** 新增申请明细行 */
    function addRow() {
        var tbody = document.getElementById('itemBody');
        var tr = document.createElement('tr');

        var options = '<option value="">请选择物品</option>';
        for (var i = 0; i < goodsData.length; i++) {
            var g = goodsData[i];
            options += '<option value="' + g.id + '">'
                    + g.name + '（' + g.unit + '，库存 ' + g.stock + '）</option>';
        }

        tr.innerHTML = '<td><select name="goodsId" onchange="onGoodsChange(this)">' + options + '</select></td>'
                + '<td><span class="rowPrice">0.00</span></td>'
                + '<td><input type="number" name="num" value="1" min="1" oninput="calcRow(this)"></td>'
                + '<td><span class="rowAmount">0.00</span></td>'
                + '<td><a href="javascript:void(0)" style="color:#d93026" onclick="removeRow(this)">删除</a></td>';
        tbody.appendChild(tr);
    }

    /** 选择物品后带出单价 */
    function onGoodsChange(select) {
        var goodsId = parseInt(select.value, 10);
        var tr = select.closest('tr');
        for (var i = 0; i < goodsData.length; i++) {
            if (goodsData[i].id === goodsId) {
                tr.querySelector('.rowPrice').innerText = goodsData[i].price.toFixed(2);
                break;
            }
        }
        calcRow(select);
    }

    /** 计算小计与总金额 */
    function calcRow(element) {
        var tr = element.closest('tr');
        var price = parseFloat(tr.querySelector('.rowPrice').innerText) || 0;
        var num = parseInt(tr.querySelector('input[name=num]').value, 10) || 0;
        tr.querySelector('.rowAmount').innerText = (price * num).toFixed(2);
        calcTotal();
    }

    /** 汇总总金额 */
    function calcTotal() {
        var rows = document.querySelectorAll('#itemBody tr');
        var total = 0;
        for (var i = 0; i < rows.length; i++) {
            total += parseFloat(rows[i].querySelector('.rowAmount').innerText) || 0;
        }
        document.getElementById('totalAmount').innerText = total.toFixed(2);
    }

    /** 删除明细行 */
    function removeRow(link) {
        var tr = link.closest('tr');
        tr.parentNode.removeChild(tr);
        calcTotal();
    }

    /** 提交前校验 */
    function validateForm() {
        var rows = document.querySelectorAll('#itemBody tr');
        if (rows.length === 0) {
            alert('请至少添加一条领用明细');
            return false;
        }
        for (var i = 0; i < rows.length; i++) {
            var goodsId = rows[i].querySelector('select[name=goodsId]').value;
            var num = parseInt(rows[i].querySelector('input[name=num]').value, 10);
            if (!goodsId) {
                alert('第 ' + (i + 1) + ' 行请选择物品');
                return false;
            }
            if (isNaN(num) || num <= 0) {
                alert('第 ' + (i + 1) + ' 行申请数量必须大于 0');
                return false;
            }
        }
        return true;
    }
    window.onload = function () {
        addRow();
    };
</script>
</body>
</html>
