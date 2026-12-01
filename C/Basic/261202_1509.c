// #include <stdio.h>
// int main()
// {
//     int arr[12][11]={};
//     int i,j;
//     for(i=0;i<11;i++)
//     {
//         for(j=0;j<10;j++)
//         {
//             scanf("%d", &arr[i][j]);
//         }
//     }
//     for(j=0;j<10;j++)
//     {
//         if(arr[10][j]==1)
//         {
//             int n = 0;
//             for(i=9;i>=0;i--)
//             {
//                 if(arr[i][j] > 0)
//                 {
//                     printf("%d crash", j+1);
//                     printf("\n");
//                     break;
//                 }
//                 else if(arr[i][j] < 0)
//                 {
//                     printf("%d fall", j+1);
//                     printf("\n");
//                     break;
//                 }
//                 else if(arr[i][j]==0)
//                 {
//                     n+=1;
//                     if(n==9)
//                     {
//                         printf("%d safe", j+1);
//                         printf("\n");
//                     }
//                 }
//             }
//         }
//     }
//     return 0;
// }