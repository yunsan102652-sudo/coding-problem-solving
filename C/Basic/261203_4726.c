// #include <stdio.h>
// int arr[100001]={};
// int n,k;
// int x=0;
// int y=-100000;
// int f()
// {
//     for(int i=0;i<n-k+1;i++)
//     {
//         int x = 0;
//         for(int j=i;j<i+k;j++)
//         {
//             x += arr[j];
//         }
//         if(x > y)
//         {
//             y = x;
//         }
//     }
//     return y;
// }

// int main()
// {
//     scanf("%d %d", &n, &k);
//     for(int i=0;i<n;i++)
//     {
//         scanf("%d", &arr[i]);
//     }
//     printf("%d", f());
//     return 0;
// }

// #include <stdio.h>
// #include <stdlib.h>
// int arr[10001]={};
// int main()
// {
//     int n;
//     scanf("%d", &n);
//     arr[0]=1;
//     arr[1]=2;
//     arr[2]=6;
//     for(int i=3;i<=n;i++)
//     {
//         arr[i]=(arr[i-1]+arr[i-2]+arr[i-3]*3)%1000;
//     }
//     printf("%d", arr[n]);
//     return 0;
// }