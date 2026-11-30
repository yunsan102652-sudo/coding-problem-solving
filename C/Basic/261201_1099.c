// #include <stdio.h>
// int main()
// {
//     int arr[11][11]={};
//     int i,j,ant;
//     for(i=1;i<=10;i++)
//     {
//         for(j=1;j<=10;j++)
//         {
//             scanf("%d", &arr[i][j]);
//         }
//     }
//     i=2;
//     j=2;
//     for(ant=0;ant<20;ant++)
//     {
//         if(arr[i][j]==2)
//         {
//             arr[i][j]=9;
//             break;
//         }
//         arr[i][j]=9;
//         if(arr[i][j+1]!=1)
//         {
//             j++;
//         }
//         else if(arr[i+1][j]!=1)
//         {
//             i++;
//         }
//         else
//         {
//             break;
//         }
//     }
//     for(i=1;i<=10;i++)
//     {
//         for(j=1;j<=10;j++)
//         {
//             printf("%d ", arr[i][j]);
//         }
//         printf("\n");
//     }
//     return 0;
// }