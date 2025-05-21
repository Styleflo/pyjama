target triple = "arm64-apple-darwin"
target datalayout = "e-m:e-p270:32:32-p271:32:32-p272:64:64-i64:64-f80:128-n8:16:32:64-S128"

@.str.7 = private unnamed_addr constant [1 x i8] c"\00", align 1
@.str.6 = private unnamed_addr constant [5 x i8] c") = \00", align 1
@.str.5 = private unnamed_addr constant [3 x i8] c"F(\00", align 1
@.str.4 = private unnamed_addr constant [35 x i8] c"20 premiers nombres de Fibonacci :\00", align 1
@.str.3 = private unnamed_addr constant [19 x i8] c"------------------\00", align 1
@.str.2 = private unnamed_addr constant [4 x i8] c"%s\0A\00", align 1
@.str.1 = private unnamed_addr constant [19 x i8] c"Suite de Fibonacci\00", align 1
@.str.0 = private unnamed_addr constant [4 x i8] c"%d\0A\00", align 1
declare i32 @printf(i8* nocapture readonly, ...)

@limit = common global i32 0, align 4
@i = common global i32 0, align 4
@fib_value = common global i32 0, align 4

define i32 @fibonacci(i32 %n) {
entry:
  %f_n_2.addr = alloca i32, align 4
  %f_n_1.addr = alloca i32, align 4
  %n.addr = alloca i32, align 4
  store i32 %n, i32* %n.addr, align 4
  %t0 = load i32, i32* %n.addr, align 4
  %t1 = icmp sle i32 %t0, 1
  br i1 %t1, label %if.then0, label %if.end2
if.then0:
  %t2 = load i32, i32* %n.addr, align 4
  ret i32 %t2
  br label %if.end2
if.end2:
  %t3 = load i32, i32* %n.addr, align 4
  %t4 = sub nsw i32 0, 1
  %t5 = add nsw i32 %t3, %t4
  %t6 = call i32 @fibonacci(i32 %t5)
  store i32 %t6, i32* %f_n_1.addr, align 4
  %t7 = load i32, i32* %n.addr, align 4
  %t8 = sub nsw i32 0, 2
  %t9 = add nsw i32 %t7, %t8
  %t10 = call i32 @fibonacci(i32 %t9)
  store i32 %t10, i32* %f_n_2.addr, align 4
  %t11 = load i32, i32* %f_n_1.addr, align 4
  %t12 = load i32, i32* %f_n_2.addr, align 4
  %t13 = add nsw i32 %t11, %t12
  ret i32 %t13
}

define i32 @main() {
entry:
  %t0 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t1 = getelementptr inbounds [19 x i8], [19 x i8]* @.str.1, i64 0, i64 0
  %t2 = call i32 (i8*, ...) @printf(i8* %t0, i8* %t1)
  %t3 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t4 = getelementptr inbounds [19 x i8], [19 x i8]* @.str.3, i64 0, i64 0
  %t5 = call i32 (i8*, ...) @printf(i8* %t3, i8* %t4)
  store i32 20, i32* @limit, align 4
  %t6 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t7 = getelementptr inbounds [35 x i8], [35 x i8]* @.str.4, i64 0, i64 0
  %t8 = call i32 (i8*, ...) @printf(i8* %t6, i8* %t7)
  store i32 0, i32* @i, align 4
  %t9 = load i32, i32* @limit, align 4
  br label %for.header3
for.header3:
  %t10 = load i32, i32* @i, align 4
  %t11 = icmp slt i32 %t10, %t9
  br i1 %t11, label %for.body4, label %for.exit5
for.body4:
  %t12 = load i32, i32* @i, align 4
  %t13 = call i32 @fibonacci(i32 %t12)
  store i32 %t13, i32* @fib_value, align 4
  %t14 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t15 = getelementptr inbounds [3 x i8], [3 x i8]* @.str.5, i64 0, i64 0
  %t16 = call i32 (i8*, ...) @printf(i8* %t14, i8* %t15)
  %t17 = load i32, i32* @i, align 4
  %t18 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.0, i64 0, i64 0
  %t19 = call i32 (i8*, ...) @printf(i8* %t18, i32 %t17)
  %t20 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t21 = getelementptr inbounds [5 x i8], [5 x i8]* @.str.6, i64 0, i64 0
  %t22 = call i32 (i8*, ...) @printf(i8* %t20, i8* %t21)
  %t23 = load i32, i32* @fib_value, align 4
  %t24 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.0, i64 0, i64 0
  %t25 = call i32 (i8*, ...) @printf(i8* %t24, i32 %t23)
  %t26 = getelementptr inbounds [4 x i8], [4 x i8]* @.str.2, i64 0, i64 0
  %t27 = getelementptr inbounds [1 x i8], [1 x i8]* @.str.7, i64 0, i64 0
  %t28 = call i32 (i8*, ...) @printf(i8* %t26, i8* %t27)
  %t29 = add nsw i32 %t10, 1
  store i32 %t29, i32* @i, align 4
  br label %for.header3
for.exit5:
  ret i32 0
}
