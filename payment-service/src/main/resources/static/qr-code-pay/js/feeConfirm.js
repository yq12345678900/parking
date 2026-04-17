var ctx;
function init(url) {	ctx = url;}

$(function()
{
	$('#btnPay').click(function()
	{
		//document.getElementById('btnPay').disabled = true;
		$(this).attr('disabled',true);
		var params = {};
		params.parklotId = document.getElementById('parklotId').value;
		params.parklotName = document.getElementById('parklotName').value;
		params.parkpotId = document.getElementById('parkpotId').value;
		params.bizUuid = document.getElementById('bizUuid').value;
		params.startTime = document.getElementById('startTime').value;
		params.leaveTime = document.getElementById('leaveTime').value;
		params.timeLength = document.getElementById('timeLength').value;		
		params.carNumber = document.getElementById('carNumber').value;		
		params.payTimeOut = document.getElementById('payTimeOut').value;			
		params.feeAmount = document.getElementById('feeAmount').value;	
		params.disAmount = document.getElementById('disAmount').value;	
		params.paidAmount = document.getElementById('paidAmount').value;
		params.dueAmount = document.getElementById('dueAmount').value;
		params.scanSource = document.getElementById('scanSource').value;	
		params.repeatToken = document.getElementById('repeatToken').value;
		
		$.ajax(
		{
			async:false,
    		url:ctx+'dopay',
    		type:'post',
			dataType:'json',
    		data:params,
    		success:function(data)
    		{
    			if(data.ERRCODE==1) 
    			{
    				alert(data.ERRMSG);  
    			}
    			else
    			{
    				var redirectUrl = data.redirectUrl; 
    				//alert(redirectUrl);
    		        window.location.href = redirectUrl; 
    			}
			},
			error: function(e)
			{
				//alert(e.responseText);
				alert("支付遇到问题!");  
			}
		})
	})
})
