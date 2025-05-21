target triple = "x86_64-unknown-linux-gnu"
target datalayout = "e-m:e-p270:32:32-p271:32:32-p272:64:64-i64:64-f80:128-n8:16:32:64-S128"

@.str.0 = private unnamed_addr constant [4 x i8] c"%d\0A\00", align 1
;declare i32 @printf(i8* nocapture readonly, ...)

;@l = common global i32 0, align 4
@l = global [3 x i32]* null
define i32 @main() {
entry:
  %t0 = alloca [3 x i32], align 4
  %t1 = getelementptr inbounds [3 x i32], [3 x i32]* %t0, i32 0, i32 0
  store i32 1, i32* %t1, align 4
  %t2 = getelementptr inbounds [3 x i32], [3 x i32]* %t0, i32 0, i32 1
  store i32 2, i32* %t2, align 4
  %t3 = getelementptr inbounds [3 x i32], [3 x i32]* %t0, i32 0, i32 2
  store i32 3, i32* %t3, align 4
  ;store i32 %t0, i32* @l, align 4
  store [3 x i32]* %t0, [3 x i32]** @l, align 4
  ret i32 0
}
