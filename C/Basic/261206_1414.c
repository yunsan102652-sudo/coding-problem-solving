// #include <stdio.h>
// #include <string.h>
// int main()
// {
// 	char str[101]={};
// 	scanf("%s", str);
// 	int i;
// 	int a = 0;
// 	int b = 0;
// 	for(int i=0;str[i]!='\0';i++)
// 	{
// 		if(str[i]==67||str[i]==99)
// 		{
// 			a += 1;
// 		}
// 	}
// 	printf("%d", a);
// 	printf("\n");
// 	for(int i=0;str[i]!='\0';i++)
// 	{
// 		if(str[i]==67&&str[i+1]==67||str[i]==67&&str[i+1]==99||str[i]==99&&str[i+1]==99||str[i]==99&&str[i+1]==67)
// 		{
// 			b += 1;
// 		}
// 	}
// 	printf("%d", b);
// 	return 0;
// }