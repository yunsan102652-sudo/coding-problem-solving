// #include <stdio.h>
// #include <string.h>
// int main()
// {
// 	char a[101]={};
// 	char b[101]={};
// 	scanf("%s", a);
// 	scanf("%s", b);
// 	int x = strlen(a);
// 	int y = strlen(b);
// 	int i=0;
// 	int j=0;
// 	if(x > y)
// 	{
// 		printf("%s %s", b, a);
// 	}
// 	else if(y > x)
// 	{
// 		printf("%s %s", a, b);
// 	}
// 	else
// 	{
// 		for(int i=0;a[i]!='\0';i++)
// 		{
// 			if(a[i]>b[i])
// 			{
// 				printf("%s %s", b, a);
// 				break;
// 			}
// 			else if(a[i]<b[i])
// 			{
// 				printf("%s %s", a, b);
// 				break;
// 			}
// 			else
// 			{
// 				i+=1;
// 			}
// 		}
// 	}
// 	return 0;
// }