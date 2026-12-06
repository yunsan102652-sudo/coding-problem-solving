// #include <stdio.h>
// #include <stdlib.h>
// #include <string.h>
// int main()
// {
//     char str[201]={};
//     fgets(str, 201, stdin);
//     for(int i=0;str[i]!='\0';i++)
// 	{
// 		if(str[i]>=100&&str[i]<=122)
// 		{
// 			str[i]-=3;
// 			printf("%c",str[i]);
// 		}
// 		else if(str[i]==97)
// 		{
// 			printf("x");
// 		}
// 		else if(str[i]==98)
// 		{
// 			printf("y");
// 		}
// 		else if(str[i]==99)
// 		{
// 			printf("z");
// 		}
// 		else if(str[i]==' ')
// 		{
// 			printf(" ");
// 		}
// 	}
// 	return 0;
// }