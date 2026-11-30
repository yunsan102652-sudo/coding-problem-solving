// #include <stdio.h>
// int main()
// {
//     int arr[20][20]={};
//     int i,j,n,a,b;
//     for(i=0;i<19;i++)
//     {
//         for(j=0;j<19;j++)
//         {
//             scanf("%d", &arr[i][j]);
//         }
//     }
//     scanf("%d", &n);
//     for(i=1;i<=n;i++)
//     {
//         scanf("%d %d", &a, &b);
//         a -=1;
//         b -=1;
//         for(j=0;j<19;j++)
//         {
//             if(arr[a][j]==0)
//             {
//                 arr[a][j]=1;
//             }
//             else
//             {
//                 arr[a][j]=0;
//             }
//         }
//         for(j=0;j<19;j++)
//         {
//             if(arr[j][b]==0)
//             {
//                 arr[j][b]=1;
//             }
//             else
//             {
//                 arr[j][b]=0;
//             }
//         }
//     }
//     for(i=0;i<19;i++)
//     {
//         for(j=0;j<19;j++)
//         {
//             printf("%d ", arr[i][j]);
//         }
//         printf("\n");
//     }
//     return 0;
// }