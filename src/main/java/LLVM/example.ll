
;pour l'optimiser (optionnel) : opt -S -O2 my_program.ll -o my_program.opt.ll
;pour le transformer en assembleur: llc my_program.ll -o my_program.s
;pour le linker: clang my_program.s -o my_program_executable
;pour le compiler directement: clang my_program.ll -o my_program_executable

;pour tester (optimiser puis) compiler
; pour tester directement un .ll sans passer par l'assembleur ou le compilateur:  lli my_program.ll




; Fichier: example.ll

; Déclare la fonction externe printf (de la libc)
declare i32 @printf(ptr nocapture readonly, ...)

; Chaîne de format pour printf
@.str = private unnamed_addr constant [4 x i8] c"%d\0A\00", align 1

; Définition de notre fonction main
define i32 @main() {
entry:
  ; Alloue de la mémoire sur la pile pour les variables a et b
  %a_ptr = alloca i32, align 4
  %b_ptr = alloca i32, align 4
  %result_ptr = alloca i32, align 4

  ; Stocke les valeurs 10 et 20 dans a et b
  store i32 10, ptr %a_ptr, align 4
  store i32 20, ptr %b_ptr, align 4

  ; Charge les valeurs de a et b dans des registres virtuels
  %val_a = load i32, ptr %a_ptr, align 4
  %val_b = load i32, ptr %b_ptr, align 4

  ; Effectue l'addition
  %sum = add nsw i32 %val_a, %val_b  ; nsw = No Signed Wrap

  ; Stocke le résultat
  store i32 %sum, ptr %result_ptr, align 4

  ; Charge le résultat pour l'affichage
  %result_to_print = load i32, ptr %result_ptr, align 4

  ; Appelle printf pour afficher le résultat
  ; On a besoin d'un pointeur vers la chaîne de format
  %format_str_ptr = getelementptr inbounds [4 x i8], ptr @.str, i64 0, i64 0
  call i32 (ptr, ...) @printf(ptr %format_str_ptr, i32 %result_to_print)

  ; Retourne 0 depuis main
  ret i32 0
}