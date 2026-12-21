// #include <stdio.h>
// int main()
// {
//     int n;
//     int arr[10001] = {0};
//     scanf("%d", &n);
//     arr[1] = 1;
//     arr[2] = 2;
//     arr[3] = 6;
//     for (int i = 4; i <= n; i++)
//     {
//         arr[i] = (arr[i - 1] + arr[i - 2] + arr[i - 3] * 3) % 1000;
//     }
//     printf("%d", arr[n]);
//     return 0;
// }