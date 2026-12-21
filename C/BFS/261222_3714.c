// #include <stdio.h>

// int main()
// {
//     int n;
//     int arr[10001] = {0};
//     scanf("%d", &n);
//     arr[0] = 1;
//     arr[1] = 1;
//     arr[2] = 5;
//     for (int i = 3; i <= n; i++)
//     {
//         arr[i] = (arr[i - 1] + arr[i - 2] * 4 + arr[i - 3] * 2) % 100007;
//     }
//     printf("%d", arr[n]);
//     return 0;
// }