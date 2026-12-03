// #include <stdio.h>
// int a[8]={};
// int x = 0;
// int y = 0;
// int f()
// {
// 	for(int i=0;i<7;i++)
// 	{
// 		if(a[i]%2==1)
// 		{
// 			if(x < a[i])
// 			{
// 				x=a[i];
// 			}
// 		}
// 	}
// 	return x;
// }
// int f1()
// {
// 	for(int i=0;i<7;i++)
// 	{
// 		if(a[i]%2==0)
// 		{
// 			if(y < a[i])
// 			{
// 				y=a[i];
// 			}
// 		}
// 	}
// 	return y;
// }
// int main()
// {
// 	scanf("%d %d %d %d %d %d %d", &a[0], &a[1], &a[2], &a[3], &a[4], &a[5], &a[6]);
// 	printf("%d",f()+f1());
// 	return 0;
// }