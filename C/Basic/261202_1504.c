// #include <stdio.h>
// int main()
// {
// 	int arr[100][100]={};
// 	int n,i,j;
// 	int x = 1;
// 	scanf("%d", &n);
// 	for(int i=0;i<n;i++)
// 	{
// 		if(i%2!=0)
// 		{
// 			for(int j=n-1;j>-1;j--)
// 			{
// 				arr[j][i] = x;
// 				x += 1;
// 			}
// 		}
// 		else
// 		{
// 			for(int j=0;j<n;j++)
// 			{
// 				arr[j][i] = x;
// 				x += 1;
// 			}
// 		}
// 	}
// 	for(int i=0;i<n;i++)
// 	{
// 		for(int j=0;j<n;j++)
// 		{
// 			printf("%d ", arr[i][j]);
// 		}
// 		printf("\n");
// 	}
// 	return 0;
// }