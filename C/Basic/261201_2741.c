// #include <stdio.h>
// #include <string.h>
// int main() {
//     char key[101];
//     char password[101];
//     char decode[26];
//     scanf("%s", key);
//     scanf("%s", password);
//     for (int i = 0; i < 26; i++) {
//         decode[key[i] - 'a'] = 'a' + i;
//     }
//     for (int i = 0; i < strlen(password); i++) {
//         printf("%c", decode[password[i] - 'a']);
//     }
//     return 0;
// }