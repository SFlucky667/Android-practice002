package com.example.a02calculator

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    //初始状态值
    private var currentNumber = "0"//初始显示“0”
    private var previousNumber = ""
    private var operator = ""
    private var isNewNumber = false//初始不是新数字状态
    private var lastResult = 0.0

    private lateinit var resultDisplay: TextView
    private lateinit var calculationDisplay: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //初始化用户界面元素
        resultDisplay = findViewById(R.id.resultDisplay)
        calculationDisplay = findViewById(R.id.calculationDisplay)


        setupButtonListeners()
    }

    //设置按钮的点击监听
    private fun setupButtonListeners() {
        //数字按钮
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        numberButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                handleNumberClick(
                    (it as Button).text.toString()
                )
            }
            //操作符按钮（加减乘除）
            val operatorButtons = listOf(
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide
            )
            operatorButtons.forEach { id ->
                findViewById<Button>(id).setOnClickListener {
                    handleOperatorClick((it as Button).text.toString())
                }
            }
            //函数按钮
            findViewById<Button>(R.id.btnEquals).setOnClickListener { handleEqualsClick() }
            findViewById<Button>(R.id.btnAC).setOnClickListener { handleClearClick() }
            findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { handlePlusMinusClick() }
            findViewById<Button>(R.id.btnPercent).setOnClickListener { handlePercentClick() }
            findViewById<Button>(R.id.btnDecimal).setOnClickListener { handleDecimalClick() }
        }
    }

    //处理数字输入
    private fun handleNumberClick(number: String) {
        if (isNewNumber) {//此时为true可以替换
            currentNumber = number
            isNewNumber = false
        } else {//此时为false，可以追加
            currentNumber = if (currentNumber == "0") number else currentNumber + number
        }//    首先的text是0，所以先输入的数字是false，追加到后面并且替换掉0，在点击运算符后isNewNumber为true，开始做替换
        updateResultDisplay()
        //根据编号获取按钮id
        val buttonId = when (number) {
            "0" -> R.id.btn0
            "1" -> R.id.btn1
            "2" -> R.id.btn2
            "3" -> R.id.btn3
            "4" -> R.id.btn4
            "5" -> R.id.btn5
            "6" -> R.id.btn6
            "7" -> R.id.btn7
            "8" -> R.id.btn8
            "9" -> R.id.btn9
            else -> R.id.btn0
        }
        addButtonClickAnimation(findViewById(buttonId))
    }

    private fun handleOperatorClick(op: String) {
        if (currentNumber.isNotEmpty() && previousNumber.isNotEmpty()) {
            calculateResult()
        }
        previousNumber = currentNumber//将当前输入的数字保存为前一个数字，用于后续计算
        operator = op
        isNewNumber = true//设置标志位，指示下一次输入数字时应该开始新的数字，而不是追加
        updateCalculationDisplay()
        // Highlight selected operator button with animation
        val operatorButton = findViewById<Button>(getOperatorButtonId(op))
        val pulseAnim = ObjectAnimator.ofFloat(operatorButton, "scaleX", 1.0f, 1.05f, 1.0f)
        pulseAnim.duration = 300
        pulseAnim.start()

        addButtonClickAnimation(operatorButton)
    }

    private fun handleEqualsClick() {
        if (previousNumber.isNotEmpty() && currentNumber.isNotEmpty()) {
            calculateResult()
            isNewNumber = true
            updateCalculationDisplay()
        }
        addButtonClickAnimation(findViewById(R.id.btnEquals))
    }

    private fun handleClearClick() {
        currentNumber = "0"
        previousNumber = ""
        operator = ""
        isNewNumber = false
        calculationDisplay.text = ""
        updateResultDisplay()
        addButtonClickAnimation(findViewById(R.id.btnAC))//将获取到的ac按钮实例作为参数，为其添加点击动画效果。
    }

    private fun handlePlusMinusClick() {
        currentNumber = if (currentNumber.startsWith("-")) {
          currentNumber.substring(1)
        } else {
            "-${currentNumber}"
        }
        updateResultDisplay()
        addButtonClickAnimation(findViewById(R.id.btnPlusMinus))
    }

   private fun handlePercentClick(){
       val value=currentNumber.toDouble()/100
       currentNumber=formatResult(value)//formatResult函数，将得到的百分比值格式化为更易读的字符串形式
       updateResultDisplay()
       addButtonClickAnimation(findViewById(R.id.btnPercent))
   }

    private fun handleDecimalClick(){
       if(!currentNumber.contains(".")){//.contains ---> string类的内置方法，用于检查字符串中是否包含指定的字符或子字符串
           currentNumber+="."
           updateResultDisplay()
       }
        addButtonClickAnimation(findViewById(R.id.btnDecimal))
    }

    private fun calculateResult(){
        val num1=previousNumber.toDouble()
        val num2=currentNumber.toDouble()
        var result=0.0

        when(operator){
            "+"->result=num1+num2
            "-"->result=num1-num2
            "×"->result=num1*num2
            "÷"-> if(num2!=0.0) result=num1/num2 else result=0.0
        }
        //更新计算器状态
        lastResult=result//保存计算结果，供后续使用
        currentNumber=formatResult(result)
        previousNumber=""//清空前一个数字
        operator=""//清空运算符

        updateResultDisplay()

        //添加结果动画效果
        val resultAnim= ObjectAnimator.ofFloat(resultDisplay,"rotationY",0f,360f)
        resultAnim.duration=500
        resultAnim.start()
        //ObjectAnimator ：Android属性动画框架，用于实现旋转效果,resultDisplay是动画的目标对象
    }

    //将计算结果格式化为更易读的字符串形式
    private fun formatResult(result:Double):String{
        return if(result==result.toLong().toDouble()){
            result.toLong().toString()
        }else{
            result.toString()
        }
    }

    //更新计算器的结果显示区域，并为显示内容添加增加的视觉动画效果
    private fun updateResultDisplay(){
        val scaleAnim=ObjectAnimator.ofFloat(resultDisplay,"scaleX",1.0f,1.1f,1.0f)
        scaleAnim.duration=300
        scaleAnim.start()

//        val fadeIn = ObjectAnimator.ofFloat(resultDisplay, "alpha", 0.5f, 1.0f)
//        fadeIn.duration = 300
//        fadeIn.start()
        resultDisplay.text=currentNumber
    }

    //更新计算器的计算过程显示区域
private fun updateCalculationDisplay(){
    if(previousNumber.isNotEmpty()&&operator.isNotEmpty()){
        calculationDisplay.text="$previousNumber $operator"
    }else if(currentNumber.isNotEmpty()&&operator.isEmpty()&&previousNumber.isEmpty()){
        calculationDisplay.text=""
    }
}
    private fun getOperatorButtonId(op: String): Int {
        return when (op) {
            "+" -> R.id.btnPlus
            "-" -> R.id.btnMinus
            "×" -> R.id.btnMultiply
            "÷" -> R.id.btnDivide
            else -> R.id.btnPlus
        }
    }


    private fun addButtonClickAnimation(button:Button){
//         增加了按钮的点击动画，具有缩放和颜色的变化
        val scaleDown=ScaleAnimation(
            1.0f,0.9f,1.0f,0.9f,
            ScaleAnimation.RELATIVE_TO_SELF,0.5f,
            ScaleAnimation.RELATIVE_TO_SELF,0.5f
        )
        scaleDown.duration=100
        val scaleUp = ScaleAnimation(
            0.9f, 1.0f, 0.9f, 1.0f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        )
        scaleUp.duration = 100
//点击时临时更换按钮颜色
        val originalColor=button.backgroundTintList//保存按钮原始颜色
        if (button.id in listOf(R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDecimal)) {
            button.setBackgroundColor(android.graphics.Color.parseColor("#5A5A5A"))
        } else if (button.id in listOf(R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide, R.id.btnEquals)) {
            button.setBackgroundColor(android.graphics.Color.parseColor("#FFB03B"))
        } else {
            button.setBackgroundColor(android.graphics.Color.parseColor("#4A4A4A"))
        }
        scaleDown.setAnimationListener(object:Animation.AnimationListener{
            override fun onAnimationStart(animation:Animation){}
            override  fun onAnimationEnd(animation: Animation){
                button.startAnimation(scaleUp)
                button.backgroundTintList=originalColor//同时恢复按钮原始颜色
            }
            override fun onAnimationRepeat(animation: Animation) {}
        })
      button.startAnimation(scaleDown)
    }

}