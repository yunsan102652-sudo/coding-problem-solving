// #include <stdio.h>
// #include <stdlib.h>
// int n;
// int arr[16][3]={};
// int a = 1000000000;
// void f(int num, int color, int sum)
// {
// 	if(num==n)
// 	{
// 		if(sum<a)
// 		{
// 			a = sum;
// 		}
// 		return;
// 	}
// 	for(int i=0; i<3; i++)
// 	{
// 		if(i==color)
// 		{
// 			continue;
// 		}
// 		f(num+1,i,sum+arr[num][i]);
// 	}
// }
// int main()
// {
// 	scanf("%d", &n);
// 	for(int i=0; i<n; i++)
// 	{
// 		scanf("%d %d %d", &arr[i][0], &arr[i][1], &arr[i][2]);
// 	}
// 	f(0,-1,0);
// 	printf("%d", a);
// 	return 0;
// }