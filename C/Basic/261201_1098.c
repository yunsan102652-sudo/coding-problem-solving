// #include <stdio.h>
// int main()
// {
//     int arr[101][101]={};
//     int i,j,h,w,n,l,d,x,y;
//     scanf("%d %d", &h, &w);
//     scanf("%d", &n);
//     for(i=1;i<=n;i++)
//     {
//         scanf("%d %d %d %d", &l,&d,&x,&y);
//         for(j=1;j<=l;j++)
//         {
//             if(d==0)
//             {
//                 arr[x][y]+=1;
//                 y+=1;
//             }
//             else if(d==1)
//             {
//                 arr[x][y]+=1;
//                 x+=1;
//             }
//         }
//     }
//     for(i=1;i<=h;i++)
//     {
//         for(j=1;j<=w;j++)
//         {
//             printf("%d ", arr[i][j]);
//         }
//         printf("\n");
//     }
//     return 0;
// }