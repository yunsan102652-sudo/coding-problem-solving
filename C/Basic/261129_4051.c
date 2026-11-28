#include <stdio.h>
int main()
{
    double s,e;
    double c=0;
    double time=0;
    int i,j;
    for(i=0;i<5;i++)
    {
        scanf("%lf %lf", &s, &e);
        
    }
    c=time*10000;
    if(time>=15)
    {
        c=c*0.95;
    }
    else if(time<=5)
    {
        c=c*1.05;
    }
    printf("%.0lf", c);
}