var ctx;
function init(url) {ctx = url;}

$(function()
{
	var num = 6;
	$('#textBox').hide();
	$('#provienceBox').show();
	//从缓存读取上次输入的车牌号
	var strOne=localStorage.getItem("strOne");
	if(strOne) {document.querySelectorAll(".carLicenseMain li")[0].textContent = strOne;}
	var strTwo=localStorage.getItem("strTwo");
	if(strTwo){document.querySelectorAll(".carLicenseMain li")[1].textContent = strTwo;}
	var strThree=localStorage.getItem("strThree");
	if(strThree){document.querySelectorAll(".carLicenseMain li")[2].textContent = strThree;}
	var strFour=localStorage.getItem("strFour");
	if(strFour){document.querySelectorAll(".carLicenseMain li")[3].textContent = strFour;}
	var strFive=localStorage.getItem("strFive");
	if(strFive){document.querySelectorAll(".carLicenseMain li")[4].textContent = strFive;}
	var strSix=localStorage.getItem("strSix");
	if(strSix){document.querySelectorAll(".carLicenseMain li")[5].textContent = strSix;}
	var strSeven=localStorage.getItem("strSeven");
	if(strSeven){document.querySelectorAll(".carLicenseMain li")[6].textContent = strSeven;}
	var strEight=localStorage.getItem("strEight");
	if(strEight)
	{
		$("#numEight").removeClass('xinnengyuan');
		document.querySelectorAll(".carLicenseMain li")[7].textContent = strEight;
		num = 7;
	}
	else
	{
		$("#numEight").addClass('xinnengyuan');
		num = 6;
	}
	
	//切换键盘
	$('.changeContentBtn').click(function()
	{
		if($(this).html()=='ABC')
		{
			$('#textBox').show();
			$('#provienceBox').hide();
		}
		else
		{
			$('#textBox').hide();
			$('#provienceBox').show();
		}
	})
	
	//车牌号中方框的点击事件
	$('.carLicenseMain ul').on("click","li",function()
	{
		var index = $(this).index();
		$(this).addClass('active').siblings().removeClass("active");
		//点击的是新能源输入框
		if(index == 7)
		{
			$(this).removeClass('xinnengyuan');
			num = 7;
		}
		if(index > 0)
		{
			$('#textBox').show();
			$('#provienceBox').hide();
		}
		else
		{
			$('#provienceBox').show();
			$('#textBox').hide();
		}
	})
	
	//获取当前车牌数字索引
	function getIndex()
	{
		var index = 0;
		$('.carLicenseMain ul li').each(function()
		{
			var reg = new RegExp('active');
			if(reg.test($(this).attr('class')))
			{
				index = $(this).index();
			}
		})
		return index;
	}
	
	//自定义键盘处理函数（当前焦点向后移）
	function keyboard(num,self)
	{
		var index = getIndex();
		if(index == 0)
		{
			$('#textBox').show();
			$('#provienceBox').hide();
		}
		if(index == num) $('.carLicenseMain ul li.active').html($(self).html());
		else $('.carLicenseMain ul li.active').html($(self).html()).removeClass('active').next().addClass('active');
	}
	
	//删除按钮点击事件（当前焦点向前移）
	$('.deleteBtn').click(function()
	{		
		var index = getIndex();
		$('.carLicenseMain ul li.active').html('');
		if (index == 7)
		{
			$('.carLicenseMain ul li:last-of-type').addClass('xinnengyuan');
			num = 6;
		}
		if(index > 0) $('.carLicenseMain ul li.active').removeClass('active').prev().addClass('active');
		
		if(index <= 1)
		{
			$('#textBox').hide();
			$('#provienceBox').show();
		}
		else
		{
			$('#provienceBox').hide();
			$('#textBox').show();
		}
	})
	
	//输入的车牌号的字符数
	function  getStringLen(Str)
	{
		var   i,len,code;
		if(Str==null || Str=="") return 0;
		len = Str.length;
		for(i=0;i<Str.length;i++)
		{
			code=Str.charCodeAt(i); 
			if(code>255)
			{
				len++;
			}
		}
		return   len;
	}
	
	//省份键盘点击事件
	$('#provienceBox ul li:not(.other)').click(function()
	{
		var self = this;
		keyboard(num,self);
	})
	//文本键盘点击事件
	$('#textBox ul li:not(.other)').click(function()
	{
		var self = this;
		keyboard(num,self);
	})
	
	//提交按钮点击事件
	$('#submitBtn').click(function()
	{
		//在前端缓存中记录本次的车牌号
		var Uarry=$(".carLicenseMain li");		
		var strOne=Uarry.eq(0).text();
		localStorage.setItem("strOne",strOne);	
		var strTwo=Uarry.eq(1).text();
		localStorage.setItem("strTwo",strTwo);		
		var strThree=Uarry.eq(2).text();
		localStorage.setItem("strThree",strThree);		
		var strFour=Uarry.eq(3).text();
		localStorage.setItem("strFour",strFour);
		var strFive=Uarry.eq(4).text();
		localStorage.setItem("strFive",strFive);
		var strSix=Uarry.eq(5).text();
		localStorage.setItem("strSix",strSix);
		var strSeven=Uarry.eq(6).text();
		localStorage.setItem("strSeven",strSeven);
		var strEight=Uarry.eq(7).text();
		localStorage.setItem("strEight",strEight);
		
		//提交到后台
		var carNum="";
		$(".carLicenseMain ul li").each(function(index)
		{
			carNum+=$(this).html()
		})
		//判断首位字符是不是汉字
		if(carNum.charCodeAt(0)<=255)
		{
			alert("请输入正确的车牌号！");
			return false;
		};
		//判断输入的车牌号总数
		if(getStringLen(carNum) < 8)
		{
			alert("请输入正确的车牌号！");
			return false;
		}
		
		//document.getElementById('submitBtn').disabled = true;
		$("#submitBtn").attr('disabled',true);
		$("#carNumber").val(carNum);
		var parklotId = document.getElementById('parklotId').value;
		var parkpotId = document.getElementById('parkpotId').value;		
		var scanSource = document.getElementById('scanSource').value;
		var repeatToken = document.getElementById('repeatToken').value;
		location.href=ctx + "feequery?parklotId=" + parklotId + "&parkpotId=" + parkpotId + "&scanSource=" + scanSource + "&carNumber=" + carNum + "&repeatToken=" + repeatToken;
	})
})
