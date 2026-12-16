// #include <stdio.h>
// int main()
// {
//     char c;
//     int h,k,i,j;
//     scanf("%d %d %c", &h, &k, &c);
//     if(c=='L')
//     {
//         for(i=1;i<=h;i++)
//         {
//             for(j=0;j<=i-2;j++)
//             {
//                 printf(" ");
//             }
//             for(j=1;j<=k;j++)
//             {
//                 printf("*");
//             }
//             printf("\n");
//         }
//         return 0;
//     }
//     else if(c=='R')
//     {
//         for(i=h;i>=1;i--)
//         {
//             for(j=1;j<=i-1;j++)
//             {
//                 printf(" ");
//             }
//             for(j=1;j<=k;j++)
//             {
//                 printf("*");
//             }
//             printf("\n");
//         }
//         return 0;
//     }
// }