// #include <stdio.h>
// int m,n;
// int f(int x)
// {
//     if(x==1)
//     {
//         return 0;
//     }
//     for(int i=2;i<x;i++)
//     {
//         if(x%i==0)
//         {
//             return 0;
//         }
//     }
//     return 1;
// }

// int main()
// {
//     scanf("%d", &m);
//     scanf("%d", &n);
//     int a=0;
//     int b=0;
//     for(int i=m;i<=n;i++)
//     {
//         if(f(i))
//         {
//             a+=i;
//             if(b==0)
//             {
//                 b=i;
//             }
//         }
//     }
//     if(a==0)
//     {
//         printf("-1");
//     }
//     else
//     {
//         printf("%d",a);
//         printf("\n");
//         printf("%d",b);
//     }
//     return 0;
// }